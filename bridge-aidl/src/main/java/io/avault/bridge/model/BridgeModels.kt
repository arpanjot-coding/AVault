package io.avault.bridge.model

import android.os.Build
import android.os.Parcelable
import androidx.annotation.ChecksSdkIntAtLeast
import kotlinx.parcelize.Parcelize

/**
 * Pure IPC data description of an audio capture stream. Implementation bindings live only in :helper.
 */
sealed class CapturePlan : Parcelable {

    abstract fun isSupportedForAndroidVersion(): Boolean

    @Parcelize
    data class AudioRecord(
        val audioSource: Int,
    ) : CapturePlan() {
        override fun isSupportedForAndroidVersion(): Boolean = true
    }

    @Parcelize
    object AudioPlayback : CapturePlan() {
        @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        override fun isSupportedForAndroidVersion(): Boolean =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
    }
}

@Parcelize
data class RecordingPlan(
    val primary: CapturePlan,
    val secondary: CapturePlan?,
    val isAudioChannelSplitEnabled: Boolean,
    val codec: RecordingCodec,
    val bitrate: Int,
) : Parcelable

@Parcelize
enum class RecordingFailure : Parcelable {
    CAPTURE_START_FAILED,
    CAPTURE_READ_FAILED,
    ENGINE_UNAVAILABLE,
    PERMISSION_DENIED,
    CALLER_UNTRUSTED,
}

@Parcelize
data class HelperStatus(
    val engineRunning: Boolean,
    val activationMode: String,
    val shellUid: Int,
    val hasCaptureAudioOutput: Boolean,
    val hasCaptureVoiceCommOutput: Boolean,
    val voipDetectionEnabled: Boolean,
) : Parcelable

@Parcelize
data class VoipCallEvent(
    val eventId: String,
    val packageName: String,
    val callerName: String?,
    val rawHandle: String?,
    val isIncoming: Boolean,
    val isVoipAudio: Boolean,
    val isActive: Boolean,
    val timestampMs: Long,
) : Parcelable
