/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import android.media.MediaRecorder
import io.avault.bridge.model.CapturePlan as BridgeCapturePlan
import io.avault.bridge.model.RecordingCodec as BridgeCodec
import io.avault.bridge.model.RecordingFailure as BridgeFailure
import io.avault.dialer.data.recording.CapturePlan as LegacyCapturePlan
import io.avault.dialer.data.recording.RecordingCodec as LegacyCodec
import io.avault.dialer.data.recording.RecordingFailure as LegacyFailure
import io.avault.dialer.data.recording.RecordingPlan as LegacyPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeMappingsTest {

    @Test
    fun legacyRecordingPlan_mapsCleanlyToBridgePlan() {
        val legacy = LegacyPlan(
            primary = LegacyCapturePlan.AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION),
            secondary = LegacyCapturePlan.AudioPlayback,
            isAudioChannelSplitEnabled = true,
            codec = LegacyCodec.OPUS,
            bitrate = 32_000
        )

        val mapped = legacy.toBridgePlan()
        assertEquals(BridgeCodec.OPUS, mapped.codec)
        assertEquals(32_000, mapped.bitrate)
        assertTrue(mapped.isAudioChannelSplitEnabled)
        assertEquals(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            (mapped.primary as BridgeCapturePlan.AudioRecord).audioSource
        )
        assertTrue(mapped.secondary is BridgeCapturePlan.AudioPlayback)
    }

    @Test
    fun allCodecsAndFailuresMapBetweenLegacyAndBridgeModels() {
        for (codec in LegacyCodec.entries) {
            val bridge = codec.toBridgeCodec()
            assertEquals(codec.key, bridge.key)
            assertEquals(codec.defaultBitRate, bridge.defaultBitRate)
            assertEquals(codec.containerExtension, bridge.containerExtension)
            assertEquals(codec.isStereoOnly, bridge.isStereoOnly)
            assertEquals(codec.titleResId, bridge.toTitleResId())
        }

        assertEquals(LegacyFailure.CAPTURE_READ_FAILED, BridgeFailure.CAPTURE_READ_FAILED.toLegacyFailure())
        assertEquals(LegacyFailure.CAPTURE_START_FAILED, BridgeFailure.CAPTURE_START_FAILED.toLegacyFailure())
        assertEquals(LegacyFailure.CAPTURE_START_FAILED, BridgeFailure.ENGINE_UNAVAILABLE.toLegacyFailure())
        assertEquals(LegacyFailure.CAPTURE_START_FAILED, BridgeFailure.PERMISSION_DENIED.toLegacyFailure())
        assertEquals(LegacyFailure.CAPTURE_START_FAILED, BridgeFailure.CALLER_UNTRUSTED.toLegacyFailure())
    }
}
