package io.avault.helper.voip

import android.app.Notification
import android.app.Person
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.annotation.RequiresApi
import io.avault.bridge.AppCallSources
import io.avault.bridge.model.VoipCallEvent
import io.avault.helper.bootstrap.HelperPreferences
import java.util.UUID

internal fun isSupportedOngoingCallNotice(
    packageName: String, category: String?, callType: Int, callStyle: Boolean = false,
): Boolean = packageName in AppCallSources.packages &&
    (category == Notification.CATEGORY_CALL || (category == null && callStyle)) &&
    callType == Notification.CallStyle.CALL_TYPE_ONGOING

internal fun callPersonName(value: CharSequence?): String? =
    value?.toString()?.replace(Regex("[\\p{Cc}\\p{Zl}\\p{Zp}\\u202A-\\u202E\\u2066-\\u2069]+"), " ")
        ?.trim()?.take(100)?.trimEnd()?.takeIf { it.isNotEmpty() }

internal enum class NoticeAction { WAIT, PROMPT, AUTOMATIC }

internal fun noticeAction(optedIn: Boolean, fresh: Boolean, inCommunication: Boolean, expired: Boolean): NoticeAction =
    when {
        !optedIn || !fresh -> NoticeAction.PROMPT
        inCommunication -> NoticeAction.AUTOMATIC
        expired -> NoticeAction.PROMPT
        else -> NoticeAction.WAIT
    }

/** Remember which notices actually overlapped call audio. A manual prompt can precede audio. */
internal class NoticeAudioTracker {
    private val observed = mutableSetOf<String>()

    fun observe(key: String) { observed.add(key) }
    fun forget(key: String) { observed.remove(key) }
    fun onAudioEnded(): List<String> = observed.toList().also { observed.clear() }
}

// Keep the API 31 listener type out of service fields and the initialisation path on API 30.
@RequiresApi(Build.VERSION_CODES.S)
private fun observeAudioMode(
    audio: AudioManager, executor: java.util.concurrent.Executor, onModeChanged: (Int) -> Unit,
): () -> Unit {
    val listener = AudioManager.OnModeChangedListener { mode -> onModeChanged(mode) }
    audio.addOnModeChangedListener(executor, listener)
    return { audio.removeOnModeChangedListener(listener) }
}

/** Only the structured CallStyle person field can supply a name. Never read message text or titles. */
class AppCallNotificationService : NotificationListenerService() {
    private val preferences by lazy { HelperPreferences(applicationContext) }
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private val published = mutableMapOf<String, VoipCallEvent>()
    private val pending = mutableMapOf<String, Runnable>()
    private val automatic = mutableSetOf<String>()
    private val ended = mutableSetOf<String>()
    private var stopObserving: (() -> Unit)? = null
    private var connected = false
    private val callAudio = NoticeAudioTracker()
    private var stopWatchingMode: (() -> Unit)? = null
    private val watchingMode get() = stopWatchingMode != null

    private fun onAudioModeChanged(mode: Int) {
        if (!connected || !watchingMode) return
        if (mode == AudioManager.MODE_IN_COMMUNICATION) {
            published.keys.forEach(callAudio::observe)
            pending.keys.toList().forEach {
                callAudio.observe(it)
                checkWaiting(it, expired = false)
            }
        } else {
            // A stale ongoing notification after hangup must not sustain even a manual capture.
            callAudio.onAudioEnded().forEach { key ->
                endNotice(key)
                ended.add(key)
            }
        }
    }

    override fun onListenerConnected() {
        connected = true
        stopObserving?.invoke()
        stopObserving = preferences.observeVoipDetection(::refreshNotices)
        refreshNotices()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (connected) updateNotice(sbn, fresh = true)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        endNotice(sbn.key)
    }

    override fun onListenerDisconnected() = disconnect()

    override fun onDestroy() {
        disconnect()
        super.onDestroy()
    }

    private fun watchMode(enabled: Boolean) {
        if (watchingMode == enabled) return
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            stopWatchingMode = runCatching { observeAudioMode(audio, mainExecutor, ::onAudioModeChanged) }.getOrNull()
        } else {
            val unsubscribe = stopWatchingMode
            stopWatchingMode = null
            runCatching { unsubscribe?.invoke() }
        }
    }

    private fun refreshNotices() {
        val enabled = connected && preferences.voipDetectionEnabled && Build.VERSION.SDK_INT >= 34
        watchMode(enabled)
        pending.keys.toList().forEach(::endNotice)
        if (!enabled) {
            published.keys.toList().forEach(::endNotice)
            ended.clear()
            return
        }
        if (!preferences.automaticAppCalls) {
            automatic.toList().forEach { key ->
                endNotice(key)
                ended.add(key)
            }
        }
        // Reconnecting or changing settings must never auto-start an already displayed call.
        val current = runCatching { activeNotifications }.getOrNull().orEmpty().filter {
            it.user == Process.myUserHandle() && it.packageName in AppCallSources.packages
        }
        val liveKeys = current.mapTo(mutableSetOf()) { it.key }
        ended.retainAll(liveKeys)
        published.keys.filterNot { it in liveKeys }.forEach(::endNotice)
        current.forEach { updateNotice(it, fresh = false) }
    }

    private fun checkWaiting(key: String, expired: Boolean) {
        if (!connected || key !in pending) return
        val current = runCatching { getActiveNotifications(arrayOf(key)) }.getOrNull()
            ?.singleOrNull { it.key == key }
        if (current == null) endNotice(key) else updateNotice(current, fresh = true, expired = expired)
    }

    private fun updateNotice(sbn: StatusBarNotification, fresh: Boolean, expired: Boolean = false) {
        if (Build.VERSION.SDK_INT < 34 || !preferences.voipDetectionEnabled ||
            sbn.user != Process.myUserHandle() || sbn.packageName !in AppCallSources.packages
        ) return
        val notification = sbn.notification
        if (notification.category != null && notification.category != Notification.CATEGORY_CALL) {
            endNotice(sbn.key)
            return
        }
        val key = sbn.key
        // Framework CallStyle does not always fill in CATEGORY_CALL. A plain message or a
        // missed/ringing notification must never substitute for an ongoing call.
        val ongoing = runCatching {
            isSupportedOngoingCallNotice(
                sbn.packageName, notification.category,
                notification.extras?.getInt(Notification.EXTRA_CALL_TYPE) ?: 0,
                notification.extras?.getString(Notification.EXTRA_TEMPLATE) == Notification.CallStyle::class.java.name,
            )
        }.getOrDefault(false)
        if (!ongoing) {
            endNotice(key)
            return
        }
        if (key in ended) return
        val communicating = watchingMode && runCatching { audio.mode }.getOrNull() == AudioManager.MODE_IN_COMMUNICATION
        if (communicating) callAudio.observe(key)
        if (key in published) return
        val optIn = preferences.automaticAppCalls
        val action = noticeAction(
            optedIn = optIn && watchingMode,
            fresh = fresh,
            inCommunication = communicating,
            expired = expired,
        )
        if (action == NoticeAction.WAIT) {
            // The call notification and the communication audio route can arrive in either order.
            pending.getOrPut(key) {
                Runnable { checkWaiting(key, expired = true) }.also { handler.postDelayed(it, 2_500L) }
            }
            return
        }
        pending.remove(key)?.let { handler.removeCallbacks(it) }
        val name = if (optIn) runCatching {
            callPersonName(notification.extras?.getParcelable(Notification.EXTRA_CALL_PERSON, Person::class.java)?.name)
        }.getOrNull() else null
        val event = VoipCallEvent(
            eventId = UUID.randomUUID().toString(),
            packageName = sbn.packageName,
            callerName = name,
            rawHandle = null,
            isIncoming = false, // No direction in CallStyle. AVault treats every notice as UNKNOWN.
            isVoipAudio = true,
            isActive = true,
            timestampMs = System.currentTimeMillis(),
        )
        published[key] = event
        if (action == NoticeAction.AUTOMATIC) automatic.add(key)
        VoipEventHub.dispatchAppCallNotice(this, event, automatic = key in automatic)
    }

    private fun endNotice(key: String) {
        callAudio.forget(key)
        ended.remove(key)
        pending.remove(key)?.let { handler.removeCallbacks(it) }
        automatic.remove(key)
        val event = published.remove(key) ?: return
        VoipEventHub.dispatchAppCallNotice(this, event.copy(isActive = false, timestampMs = System.currentTimeMillis()))
    }

    private fun disconnect() {
        connected = false
        stopObserving?.invoke()
        stopObserving = null
        refreshNotices()
    }
}
