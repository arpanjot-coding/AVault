/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.voip

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.RemoteCallbackList
import io.avault.bridge.IHelperCallListener
import io.avault.bridge.IAppCallNoticeListener
import io.avault.bridge.model.VoipCallEvent
import io.avault.core.AVaultContract
import io.avault.core.logging.BridgeLogger
import io.avault.helper.bootstrap.HelperTrustConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Tracks active VoIP calls by [VoipCallEvent.eventId] so ending a secondary call
 * never clobbers another still-active VoIP call.
 */
internal class VoipCallTracker {
    private val activeCalls = LinkedHashMap<String, VoipCallEvent>()

    @Synchronized
    fun onEvent(event: VoipCallEvent): VoipCallEvent? {
        if (event.isActive) {
            activeCalls[event.eventId] = event
        } else {
            activeCalls.remove(event.eventId)
        }
        return activeCalls.values.lastOrNull()
    }

    @Synchronized
    fun activeEvents(): List<VoipCallEvent> = activeCalls.values.toList()

    @Synchronized
    fun hasActiveCall(): Boolean = activeCalls.isNotEmpty()

    @Synchronized
    fun clear() {
        activeCalls.clear()
    }
}

/**
 * Fans out VoIP call state events from [HelperVoipInCallService] to connected AIDL listeners
 * and explicitly targeted, cert-verified AVault Dialer wakeup broadcasts.
 */
object VoipEventHub {

    private const val TAG = "VoipEventHub"

    private val listeners = RemoteCallbackList<IHelperCallListener>()
    private val noticeListeners = RemoteCallbackList<IHelperCallListener>()
    private val detectionListeners = RemoteCallbackList<IAppCallNoticeListener>()
    // A late AVault bind may consume a fresh start once. Rebinding after a user stop
    // must not auto-restart the same conversation.
    private val automaticNotices = mutableSetOf<String>()
    private val broadcastLock = Any()
    private val callTracker = VoipCallTracker()
    private val noticeTracker = VoipCallTracker()
    private val wakeupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _latestEvent = MutableStateFlow<VoipCallEvent?>(null)
    val latestEvent: StateFlow<VoipCallEvent?> = _latestEvent.asStateFlow()

    fun registerListener(listener: IHelperCallListener) {
        registerAndReplay(listeners, callTracker, listener)
    }

    fun registerAppCallNoticeListener(listener: IHelperCallListener) {
        registerAndReplay(noticeListeners, noticeTracker, listener)
    }

    fun registerAppCallDetectionListener(listener: IAppCallNoticeListener) {
        synchronized(broadcastLock) {
            // Only the current cert-verified client may consume a one-shot start.
            val count = detectionListeners.beginBroadcast()
            val previous = try {
                List(count) { detectionListeners.getBroadcastItem(it) }
            } finally {
                detectionListeners.finishBroadcast()
            }
            previous.forEach { detectionListeners.unregister(it) }
            if (!detectionListeners.register(listener)) return
            for (event in noticeTracker.activeEvents()) {
                deliverNotice(listener, event)
            }
        }
    }

    private fun deliverNotice(listener: IAppCallNoticeListener, event: VoipCallEvent) {
        val fresh = System.currentTimeMillis() - event.timestampMs in 0L..15_000L
        runCatching { listener.onAppCallNotice(event, fresh && event.eventId in automaticNotices) }
            .onSuccess { automaticNotices.remove(event.eventId) }
            .onFailure { BridgeLogger.w(TAG, "Could not deliver call status", it) }
    }

    private fun registerAndReplay(
        callbacks: RemoteCallbackList<IHelperCallListener>,
        tracker: VoipCallTracker,
        listener: IHelperCallListener,
    ) {
        synchronized(broadcastLock) {
            if (!callbacks.register(listener)) return
            // Keep the snapshot ordered with live events on this one-way Binder callback.
            for (event in tracker.activeEvents()) {
                runCatching {
                    listener.onVoipCallStateChanged(if (tracker === noticeTracker) event.copy(callerName = null) else event)
                }.onFailure {
                    BridgeLogger.w(TAG, "Failed replaying active VoipCallEvent to AIDL listener", it)
                }
            }
        }
    }

    fun unregisterListener(listener: IHelperCallListener) {
        synchronized(broadcastLock) {
            listeners.unregister(listener)
        }
    }

    fun setVoipServiceEnabled(context: Context, enabled: Boolean) {
        val component = ComponentName(context, HelperVoipInCallService::class.java)
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        runCatching {
            context.packageManager.setComponentEnabledSetting(
                component,
                state,
                PackageManager.DONT_KILL_APP
            )
            BridgeLogger.i(TAG, "HelperVoipInCallService component enabled=$enabled")
        }.onFailure {
            BridgeLogger.w(TAG, "Failed toggling HelperVoipInCallService component state", it)
        }
    }

    fun dispatchEvent(context: Context, event: VoipCallEvent) {
        dispatch(context, event, callTracker, listeners)
    }

    fun dispatchAppCallNotice(context: Context, event: VoipCallEvent, automatic: Boolean = false) {
        dispatch(context, event, noticeTracker, noticeListeners, automatic)
    }

    private fun dispatch(
        context: Context,
        event: VoipCallEvent,
        tracker: VoipCallTracker,
        callbacks: RemoteCallbackList<IHelperCallListener>,
        automatic: Boolean = false,
    ) {
        synchronized(broadcastLock) {
            val remainingActive = tracker.onEvent(event)
            if (tracker === callTracker) _latestEvent.value = remainingActive
            if (tracker === noticeTracker) {
                if (event.isActive && automatic) automaticNotices.add(event.eventId)
                else automaticNotices.remove(event.eventId)
                val total = detectionListeners.beginBroadcast()
                try {
                    for (index in 0 until total) deliverNotice(detectionListeners.getBroadcastItem(index), event)
                } finally {
                    detectionListeners.finishBroadcast()
                }
            }
            val count = callbacks.beginBroadcast()
            try {
                for (i in 0 until count) {
                    val listener = callbacks.getBroadcastItem(i)
                    runCatching {
                        listener.onVoipCallStateChanged(if (tracker === noticeTracker) event.copy(callerName = null) else event)
                    }.onFailure {
                        BridgeLogger.w(TAG, "Failed delivering VoipCallEvent to AIDL listener", it)
                    }
                }
            } finally {
                callbacks.finishBroadcast()
            }
        }

        // Wake up AVault Dialer over an explicit cert-verified package broadcast (payload stays on pinned AIDL).
        val appContext = context.applicationContext
        wakeupScope.launch {
            val targetPackage = HelperTrustConfig.resolveTrustedDialerPackage(appContext)
            if (targetPackage != null) {
                val intent = Intent(AVaultContract.ACTION_VOIP_CALL_EVENT).apply {
                    setPackage(targetPackage)
                }
                runCatching {
                    appContext.sendBroadcast(intent)
                }.onFailure {
                    BridgeLogger.w(TAG, "Failed sending VoipCallEvent wakeup broadcast to $targetPackage", it)
                }
            }
        }
    }
}
