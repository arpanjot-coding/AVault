/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.services.recording

import android.content.Context
import android.media.MediaRecorder
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.data.recording.CapturePlan
import io.avault.dialer.data.recording.RecordingCodec
import io.avault.dialer.data.recording.RecordingPlan
import io.avault.dialer.data.recording.RecordingSource
import io.avault.dialer.utils.AppLogger

/**
 * Resolves the audio capture configuration that should be used for a recording session
 * based on call metadata and user preferences.
 */
class RecordingPlanResolver(
    context: Context
) {
    private val appContext = context.applicationContext
    private val preferences = AppPreferences.getInstance(appContext)

    /**
     * Resolves the recording plan based on the user preferences and the call data.
     */
    fun resolve(callData: EnrichedCallData): RecordingPlan {
        val source = preferences.getAudioSource()
        val codec = preferences.getAudioCodec()
        val bitrate = preferences.getAudioBitRate()
        val isPlaybackCaptureAllowed =
            preferences.isPlaybackCaptureAllowed() && CapturePlan.AudioPlayback.isSupportedForAndroidVersion()
        val isAudioChannelSplitEnabled = preferences.isAudioChannelSplitEnabled()

        val plan = resolveForConfiguration(
            source = source,
            codec = codec,
            bitrate = bitrate,
            isPlaybackCaptureAllowed = isPlaybackCaptureAllowed,
            isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
            isCallAudioVoIpBased = callData.isCallAudioVoIpBased,
        )
        AppLogger.d("Resolved recording plan: $plan")
        return plan
    }

    companion object {
        /**
         * Pure resolution entry point that enforces channel-split invariants and VoIP fallbacks.
         */
        fun resolveForConfiguration(
            source: RecordingSource,
            codec: RecordingCodec,
            bitrate: Int,
            isPlaybackCaptureAllowed: Boolean,
            isAudioChannelSplitEnabled: Boolean,
            isCallAudioVoIpBased: Boolean,
        ): RecordingPlan {
            val rawPlan = when {
                isCallAudioVoIpBased && isPlaybackCaptureAllowed ->
                    resolveVoIpWithPlaybackPlan(source, codec, bitrate, isAudioChannelSplitEnabled)
                isCallAudioVoIpBased ->
                    resolveVoIpMicOnlyPlan(source, codec, bitrate)
                else ->
                    resolveNormalPlan(source, codec, bitrate, isAudioChannelSplitEnabled)
            }
            // Stereo channel split is meaningful only when two distinct capture streams exist.
            return rawPlan.copy(
                isAudioChannelSplitEnabled = rawPlan.isAudioChannelSplitEnabled && (rawPlan.secondary != null)
            )
        }

        private fun resolveNormalPlan(
            source: RecordingSource,
            codec: RecordingCodec,
            bitrate: Int,
            isAudioChannelSplitEnabled: Boolean
        ): RecordingPlan {
            return when (source) {
                RecordingSource.VOICE_CALL -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_CALL),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.UPLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_UPLINK),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_DOWNLINK),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_COMMUNICATION -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_RECOGNITION -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.REMOTE_SUBMIX -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.REMOTE_SUBMIX),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.UPLINK_DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_UPLINK),
                    secondary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_DOWNLINK),
                    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_COMMUNICATION_DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
                    secondary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_DOWNLINK),
                    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_RECOGNITION_DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION),
                    secondary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_DOWNLINK),
                    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
                    codec = codec,
                    bitrate = bitrate
                )
            }
        }

        private fun resolveVoIpWithPlaybackPlan(
            source: RecordingSource,
            codec: RecordingCodec,
            bitrate: Int,
            isAudioChannelSplitEnabled: Boolean
        ): RecordingPlan {
            return when (source) {
                RecordingSource.VOICE_CALL -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
                    secondary = CapturePlan.AudioPlayback,
                    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.UPLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioPlayback,
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_COMMUNICATION -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_RECOGNITION -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.REMOTE_SUBMIX -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.REMOTE_SUBMIX),
                    secondary = null,
                    isAudioChannelSplitEnabled = false,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.UPLINK_DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
                    secondary = CapturePlan.AudioPlayback,
                    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_COMMUNICATION_DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
                    secondary = CapturePlan.AudioPlayback,
                    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
                    codec = codec,
                    bitrate = bitrate
                )

                RecordingSource.MIC_VOICE_RECOGNITION_DOWNLINK -> RecordingPlan(
                    primary = CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION),
                    secondary = CapturePlan.AudioPlayback,
                    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
                    codec = codec,
                    bitrate = bitrate
                )
            }
        }

        private fun resolveVoIpMicOnlyPlan(
            source: RecordingSource,
            codec: RecordingCodec,
            bitrate: Int,
        ): RecordingPlan {
            val audioSource = when (source) {
                RecordingSource.MIC_VOICE_RECOGNITION,
                RecordingSource.MIC_VOICE_RECOGNITION_DOWNLINK -> MediaRecorder.AudioSource.VOICE_RECOGNITION
                RecordingSource.REMOTE_SUBMIX -> MediaRecorder.AudioSource.REMOTE_SUBMIX
                RecordingSource.VOICE_CALL,
                RecordingSource.UPLINK,
                RecordingSource.DOWNLINK,
                RecordingSource.MIC_VOICE_COMMUNICATION,
                RecordingSource.UPLINK_DOWNLINK,
                RecordingSource.MIC_VOICE_COMMUNICATION_DOWNLINK -> MediaRecorder.AudioSource.VOICE_COMMUNICATION
            }
            return RecordingPlan(
                primary = CapturePlan.AudioRecord(audioSource),
                secondary = null,
                isAudioChannelSplitEnabled = false,
                codec = codec,
                bitrate = bitrate
            )
        }
    }
}
