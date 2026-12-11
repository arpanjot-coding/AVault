/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording

import android.media.MediaRecorder
import io.avault.dialer.data.recording.CapturePlan
import io.avault.dialer.data.recording.RecordingCodec
import io.avault.dialer.data.recording.RecordingSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingPlanResolverTest {

    @Test
    fun resolveForConfiguration_disablesChannelSplitWhenSecondaryIsNull() {
        val singleSources = listOf(
            RecordingSource.VOICE_CALL,
            RecordingSource.UPLINK,
            RecordingSource.DOWNLINK,
            RecordingSource.MIC_VOICE_COMMUNICATION,
            RecordingSource.MIC_VOICE_RECOGNITION,
            RecordingSource.REMOTE_SUBMIX,
        )
        for (source in singleSources) {
            val plan = RecordingPlanResolver.resolveForConfiguration(
                source = source,
                codec = RecordingCodec.OPUS,
                bitrate = 16_000,
                isPlaybackCaptureAllowed = false,
                isAudioChannelSplitEnabled = true,
                isCallAudioVoIpBased = false,
            )
            assertNull("Expected null secondary for $source", plan.secondary)
            assertFalse("Expected channel split disabled when secondary is null for $source", plan.isAudioChannelSplitEnabled)
        }
    }

    @Test
    fun resolveForConfiguration_preservesChannelSplitOnlyForDualCapturePlans() {
        val cellularDual = RecordingPlanResolver.resolveForConfiguration(
            source = RecordingSource.UPLINK_DOWNLINK,
            codec = RecordingCodec.OPUS,
            bitrate = 32_000,
            isPlaybackCaptureAllowed = false,
            isAudioChannelSplitEnabled = true,
            isCallAudioVoIpBased = false,
        )
        assertTrue(cellularDual.secondary is CapturePlan.AudioRecord)
        assertTrue(cellularDual.isAudioChannelSplitEnabled)

        val voipDual = RecordingPlanResolver.resolveForConfiguration(
            source = RecordingSource.VOICE_CALL,
            codec = RecordingCodec.AAC,
            bitrate = 64_000,
            isPlaybackCaptureAllowed = true,
            isAudioChannelSplitEnabled = true,
            isCallAudioVoIpBased = true,
        )
        assertEquals(
            CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
            voipDual.primary
        )
        assertEquals(CapturePlan.AudioPlayback, voipDual.secondary)
        assertTrue(voipDual.isAudioChannelSplitEnabled)
    }

    @Test
    fun resolveForConfiguration_mapsVoipWithoutPlaybackCaptureToVoiceCommunication() {
        val planFromVoiceCall = RecordingPlanResolver.resolveForConfiguration(
            source = RecordingSource.VOICE_CALL,
            codec = RecordingCodec.OPUS,
            bitrate = 16_000,
            isPlaybackCaptureAllowed = false,
            isAudioChannelSplitEnabled = true,
            isCallAudioVoIpBased = true,
        )
        assertEquals(
            CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
            planFromVoiceCall.primary
        )
        assertNull(planFromVoiceCall.secondary)
        assertFalse(planFromVoiceCall.isAudioChannelSplitEnabled)

        val planFromUplinkDownlink = RecordingPlanResolver.resolveForConfiguration(
            source = RecordingSource.UPLINK_DOWNLINK,
            codec = RecordingCodec.OPUS,
            bitrate = 16_000,
            isPlaybackCaptureAllowed = false,
            isAudioChannelSplitEnabled = true,
            isCallAudioVoIpBased = true,
        )
        assertEquals(
            CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
            planFromUplinkDownlink.primary
        )
        assertNull(planFromUplinkDownlink.secondary)
        assertFalse(planFromUplinkDownlink.isAudioChannelSplitEnabled)

        val planFromVoiceRecognition = RecordingPlanResolver.resolveForConfiguration(
            source = RecordingSource.MIC_VOICE_RECOGNITION,
            codec = RecordingCodec.OPUS,
            bitrate = 16_000,
            isPlaybackCaptureAllowed = false,
            isAudioChannelSplitEnabled = false,
            isCallAudioVoIpBased = true,
        )
        assertEquals(
            CapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION),
            planFromVoiceRecognition.primary
        )
    }
}
