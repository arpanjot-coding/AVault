/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.data.recording

import android.media.MediaFormat
import androidx.annotation.StringRes
import io.avault.bridge.model.RecordingCodec as BridgeCodec
import io.avault.dialer.R

/**
 * UI-enriched wrapper around `:bridge-aidl`'s [BridgeCodec] that delegates codec metadata and
 * process-cached `MediaCodecList` capability checks to the shared module.
 */
enum class RecordingCodec(
    internal val bridgeCodec: BridgeCodec,
    @param:StringRes val titleResId: Int,
) {
    OPUS(
        bridgeCodec = BridgeCodec.OPUS,
        titleResId = R.string.audio_codec_opus,
    ),
    AAC(
        bridgeCodec = BridgeCodec.AAC,
        titleResId = R.string.audio_codec_aac,
    ),
    HE_AAC_V1(
        bridgeCodec = BridgeCodec.HE_AAC_V1,
        titleResId = R.string.audio_codec_he_aac_v1,
    ),
    HE_AAC_V2(
        bridgeCodec = BridgeCodec.HE_AAC_V2,
        titleResId = R.string.audio_codec_he_aac_v2,
    ),
    XHE_AAC(
        bridgeCodec = BridgeCodec.XHE_AAC,
        titleResId = R.string.audio_codec_xhe_aac,
    ),
    AMR_WB(
        bridgeCodec = BridgeCodec.AMR_WB,
        titleResId = R.string.audio_codec_amr_wb,
    );

    val key: String get() = bridgeCodec.key
    val defaultBitRate: Int get() = bridgeCodec.defaultBitRate
    val outputFormat: Int get() = bridgeCodec.outputFormat
    val mimeType: String get() = bridgeCodec.mimeType
    val containerExtension: String get() = bridgeCodec.containerExtension
    val isStereoOnly: Boolean get() = bridgeCodec.isStereoOnly
    val profile: Int? get() = bridgeCodec.profile
    val minStereoBitRate: Int? get() = bridgeCodec.minStereoBitRate

    fun applyCodecFormat(format: MediaFormat) = bridgeCodec.applyCodecFormat(format)

    fun isSupported(): Boolean = bridgeCodec.isSupported()

    fun isBitRateSupported(bitRate: Int): Boolean = bridgeCodec.isBitRateSupported(bitRate)

    companion object {
        fun fromKey(key: String): RecordingCodec = entries.find { it.key == key } ?: OPUS
    }
}
