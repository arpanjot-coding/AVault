/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import io.avault.bridge.AppCallSources
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.utils.AppLogger
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

/**
 * Loads the device's call history and combines it with AVault's saved recordings.
 */
class RecentsRepository(context: Context) {

    private val appContext = context.applicationContext

    fun hasCallLogPermission(): Boolean {
        return PermissionChecks.hasCallLogPermission(appContext)
    }

    fun observeChanges(onChanged: () -> Unit): (() -> Unit)? {
        if (!hasCallLogPermission()) return null
        val resolver = appContext.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = onChanged()
        }
        return try {
            resolver.registerContentObserver(CallLog.Calls.CONTENT_URI, true, observer)
            val unsubscribe: () -> Unit = { resolver.unregisterContentObserver(observer) }
            unsubscribe
        } catch (e: SecurityException) {
            AppLogger.w("Could not observe Android call history", e)
            null
        }
    }

    suspend fun loadSystemCalls(limit: Int = 250): List<SystemRecentCall> = withContext(Dispatchers.IO) {
        if (!hasCallLogPermission()) return@withContext emptyList()
        val safeLimit = limit.coerceAtLeast(1)

        val list = mutableListOf<SystemRecentCall>()
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION,
            CallLog.Calls.TYPE,
            CallLog.Calls.CACHED_PHOTO_URI,
            CallLog.Calls.COUNTRY_ISO,
        )
        val queryUri = CallLog.Calls.CONTENT_URI.buildUpon()
            .appendQueryParameter(CallLog.Calls.LIMIT_PARAM_KEY, safeLimit.toString())
            .build()

        val cursor = appContext.contentResolver.query(
            queryUri,
            projection,
            phoneHistorySelection,
            phoneHistoryArguments(),
            "${CallLog.Calls.DATE} DESC"
        ) ?: error("Android did not return a call history cursor")
        cursor.use {
            val idIdx = cursor.getColumnIndexOrThrow(CallLog.Calls._ID)
            val numIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val nameIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
            val dateIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val durIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION)
            val typeIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE)
            val photoIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_PHOTO_URI)
            val countryIdx = cursor.getColumnIndex(CallLog.Calls.COUNTRY_ISO)

            while (cursor.moveToNext() && list.size < safeLimit) {
                val callType = when (cursor.getInt(typeIdx)) {
                    CallLog.Calls.INCOMING_TYPE -> RecentCallType.INCOMING
                    CallLog.Calls.OUTGOING_TYPE -> RecentCallType.OUTGOING
                    CallLog.Calls.MISSED_TYPE -> RecentCallType.MISSED
                    CallLog.Calls.REJECTED_TYPE -> RecentCallType.REJECTED
                    CallLog.Calls.BLOCKED_TYPE -> RecentCallType.BLOCKED
                    CallLog.Calls.VOICEMAIL_TYPE -> RecentCallType.VOICEMAIL
                    else -> RecentCallType.UNKNOWN
                }
                list.add(
                    SystemRecentCall(
                        id = cursor.getString(idIdx) ?: list.size.toString(),
                        number = cursor.getString(numIdx).orEmpty(),
                        cachedName = cursor.getString(nameIdx)?.takeIf { it.isNotBlank() },
                        timestampMs = cursor.getLong(dateIdx),
                        durationSeconds = cursor.getLong(durIdx),
                        type = callType,
                        photoUri = cursor.getString(photoIdx),
                        countryIso = if (countryIdx >= 0) cursor.getString(countryIdx) else null,
                    )
                )
            }
        }
        if (hasCallLogPermission()) list else emptyList()
    }

    companion object {
        private const val JOIN_TIME_WINDOW_MS = 180_000L

        // Android can also expose app-owned PhoneAccounts. Keep unlabelled, SIM and
        // carrier Wi-Fi accounts. Use the same scope for Clear history as for display.
        private const val ACCOUNT = CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME
        internal val phoneHistorySelection = "($ACCOUNT IS NULL OR (" +
            AppCallSources.packages.joinToString(" AND ") { "$ACCOUNT NOT LIKE ?" } + "))"

        internal fun phoneHistoryArguments() = AppCallSources.packages.map { "$it/%" }.toTypedArray()

        /** Only Android phone calls create rows. Vault recordings can never create a call. */
        fun joinCallsWithRecordings(
            systemCalls: List<SystemRecentCall>,
            vaultEntries: List<CallLogEntry>,
            defaultRegion: String,
            canonicalNumber: (String, String) -> String?,
        ): List<JoinedRecentCall> {
            val phoneCalls = systemCalls.filterNot { it.isVoip }
            if (phoneCalls.isEmpty()) return emptyList()
            val cellularRecordings = vaultEntries.filter { it.appType.equals("Cellular", ignoreCase = true) }
            val numbers = mutableMapOf<Pair<String, String>, String>()
            fun key(raw: String, region: String): String = numbers.getOrPut(raw to region) {
                canonicalNumber(raw, region) ?: if (raw.firstOrNull() != '-' && raw.all { it.isDigit() || it in "+()-. " }) {
                    PhoneNumberManager.normalisePhoneNumber(raw)
                } else ""
            }

            val matches = phoneCalls.flatMap { sysCall ->
                val region = sysCall.countryIso?.takeIf { it.isNotBlank() } ?: defaultRegion
                matchingRecordings(sysCall, cellularRecordings) { key(it, region) }
            }.sortedWith(compareBy(RecordingMatch::distanceFromCall, RecordingMatch::distanceFromStart))
            val linked = mutableMapOf<String, CallLogEntry>()
            val usedRecordings = mutableSetOf<String>()
            for (match in matches) {
                if (match.callId !in linked && usedRecordings.add(match.recording.id)) {
                    linked[match.callId] = match.recording
                }
            }
            return phoneCalls.map { JoinedRecentCall(it, linked[it.id]) }.sortedByDescending { it.call.timestampMs }
        }

        private data class RecordingMatch(
            val callId: String,
            val recording: CallLogEntry,
            val distanceFromCall: Long,
            val distanceFromStart: Long,
        )

        private fun matchingRecordings(
            sysCall: SystemRecentCall,
            candidates: List<CallLogEntry>,
            numberKey: (String) -> String,
        ): List<RecordingMatch> {
            val expectedDirection = when (sysCall.type) {
                RecentCallType.INCOMING -> "INCOMING"
                RecentCallType.OUTGOING -> "OUTGOING"
                RecentCallType.MISSED,
                RecentCallType.REJECTED,
                RecentCallType.BLOCKED,
                RecentCallType.VOICEMAIL,
                RecentCallType.UNKNOWN -> return emptyList()
            }

            val callNumber = numberKey(sysCall.number)
            if (callNumber.isEmpty()) return emptyList()

            val callStart = sysCall.timestampMs
            val callEnd = sysCall.timestampMs + (sysCall.durationSeconds.coerceAtLeast(0L) * 1000L)
            val windowRange = (callStart - JOIN_TIME_WINDOW_MS)..(callEnd + JOIN_TIME_WINDOW_MS)

            return candidates.mapNotNull { entry ->
                if (entry.timestamp !in windowRange ||
                    !entry.callDirection.equals(expectedDirection, ignoreCase = true) ||
                    callNumber != numberKey(entry.phoneNumberOrSource)) return@mapNotNull null

                RecordingMatch(
                    callId = sysCall.id,
                    recording = entry,
                    distanceFromCall = abs(entry.timestamp - entry.timestamp.coerceIn(callStart, callEnd)),
                    distanceFromStart = abs(entry.timestamp - callStart),
                )
            }
        }

    }
}
