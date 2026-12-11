/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import io.avault.dialer.R
import io.avault.dialer.data.recording.CapturePlan as LegacyCapturePlan
import io.avault.dialer.data.recording.RecordingCodec as LegacyCodec
import io.avault.dialer.data.recording.RecordingFailure as LegacyFailure
import io.avault.dialer.data.recording.RecordingPlan as LegacyPlan
import io.avault.bridge.model.CapturePlan as BridgeCapturePlan
import io.avault.bridge.model.RecordingCodec as BridgeCodec
import io.avault.bridge.model.RecordingFailure as BridgeFailure
import io.avault.bridge.model.RecordingPlan as BridgePlan

fun LegacyCodec.toBridgeCodec(): BridgeCodec = bridgeCodec

fun BridgeCodec.toTitleResId(): Int = when (this) {
    BridgeCodec.OPUS -> R.string.audio_codec_opus
    BridgeCodec.AAC -> R.string.audio_codec_aac
    BridgeCodec.HE_AAC_V1 -> R.string.audio_codec_he_aac_v1
    BridgeCodec.HE_AAC_V2 -> R.string.audio_codec_he_aac_v2
    BridgeCodec.XHE_AAC -> R.string.audio_codec_xhe_aac
    BridgeCodec.AMR_WB -> R.string.audio_codec_amr_wb
}

fun LegacyCapturePlan.toBridgeCapturePlan(): BridgeCapturePlan = when (this) {
    is LegacyCapturePlan.AudioRecord -> BridgeCapturePlan.AudioRecord(audioSource)
    is LegacyCapturePlan.AudioPlayback -> BridgeCapturePlan.AudioPlayback
}

fun LegacyPlan.toBridgePlan(): BridgePlan = BridgePlan(
    primary = primary.toBridgeCapturePlan(),
    secondary = secondary?.toBridgeCapturePlan(),
    isAudioChannelSplitEnabled = isAudioChannelSplitEnabled,
    codec = codec.toBridgeCodec(),
    bitrate = bitrate
)

fun BridgeFailure.toDescriptionResId(): Int = when (this) {
    BridgeFailure.CAPTURE_START_FAILED -> R.string.recording_failure_capture_start_failed
    BridgeFailure.CAPTURE_READ_FAILED -> R.string.recording_failure_capture_read_failed
    BridgeFailure.ENGINE_UNAVAILABLE -> R.string.recording_helper_unavailable
    BridgeFailure.PERMISSION_DENIED -> R.string.recording_helper_permission_denied
    BridgeFailure.CALLER_UNTRUSTED -> R.string.recording_unexpected_error
}

fun BridgeFailure.toLegacyFailure(): LegacyFailure = when (this) {
    BridgeFailure.CAPTURE_START_FAILED,
    BridgeFailure.ENGINE_UNAVAILABLE,
    BridgeFailure.PERMISSION_DENIED,
    BridgeFailure.CALLER_UNTRUSTED -> LegacyFailure.CAPTURE_START_FAILED
    BridgeFailure.CAPTURE_READ_FAILED -> LegacyFailure.CAPTURE_READ_FAILED
}
