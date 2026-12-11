package io.avault.bridge.model

import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.concurrent.ConcurrentHashMap

/**
 * Pure audio codec metadata shared across Play Dialer and Helper Engine without UI resource IDs.
 */
@Parcelize
enum class RecordingCodec(
    val key: String,
    val defaultBitRate: Int,
    val outputFormat: Int,
    val mimeType: String,
    val containerExtension: String,
    val isStereoOnly: Boolean = false,
    val profile: Int? = null,
    val minStereoBitRate: Int? = null,
) : Parcelable {
    OPUS(
        key = "opus",
        defaultBitRate = 16_000,
        outputFormat = MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG,
        mimeType = MediaFormat.MIMETYPE_AUDIO_OPUS,
        containerExtension = ".ogg",
        isStereoOnly = false,
        minStereoBitRate = 32_000,
    ),
    AAC(
        key = "aac",
        defaultBitRate = 32_000,
        outputFormat = MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4,
        mimeType = MediaFormat.MIMETYPE_AUDIO_AAC,
        containerExtension = ".m4a",
        isStereoOnly = false,
        profile = MediaCodecInfo.CodecProfileLevel.AACObjectLC,
        minStereoBitRate = 64_000,
    ),
    HE_AAC_V1(
        key = "he_aac_v1",
        defaultBitRate = 12_000,
        outputFormat = MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4,
        mimeType = MediaFormat.MIMETYPE_AUDIO_AAC,
        containerExtension = ".m4a",
        isStereoOnly = false,
        profile = MediaCodecInfo.CodecProfileLevel.AACObjectHE,
        minStereoBitRate = 32_000,
    ),
    HE_AAC_V2(
        key = "he_aac_v2",
        defaultBitRate = 12_000,
        outputFormat = MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4,
        mimeType = MediaFormat.MIMETYPE_AUDIO_AAC,
        containerExtension = ".m4a",
        isStereoOnly = true,
        profile = MediaCodecInfo.CodecProfileLevel.AACObjectHE_PS,
        minStereoBitRate = 10_000,
    ),
    XHE_AAC(
        key = "xhe_aac",
        defaultBitRate = 16_000,
        outputFormat = MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4,
        mimeType = MediaFormat.MIMETYPE_AUDIO_AAC,
        containerExtension = ".m4a",
        isStereoOnly = false,
        profile = MediaCodecInfo.CodecProfileLevel.AACObjectXHE,
        minStereoBitRate = 32_000,
    ),
    AMR_WB(
        key = "amr_wb",
        defaultBitRate = 12_000,
        outputFormat = MediaMuxer.OutputFormat.MUXER_OUTPUT_3GPP,
        mimeType = MediaFormat.MIMETYPE_AUDIO_AMR_WB,
        containerExtension = ".3gp",
        isStereoOnly = false,
    );

    fun applyCodecFormat(format: MediaFormat) {
        if (mimeType == MediaFormat.MIMETYPE_AUDIO_AAC) {
            profile?.let { format.setInteger(MediaFormat.KEY_AAC_PROFILE, it) }
        }
    }

    fun isSupported(): Boolean {
        supportedCache[this]?.let { return it }
        val supported = if (profile == null) {
            encoderCodecInfos.any { codecInfo ->
                codecInfo.supportedTypes.any { it.equals(mimeType, ignoreCase = true) }
            }
        } else {
            matchingEncoderCapabilities().any()
        }
        supportedCache[this] = supported
        return supported
    }

    fun isBitRateSupported(bitRate: Int): Boolean {
        val codecCache = bitRateSupportCache.computeIfAbsent(this) { ConcurrentHashMap() }
        codecCache[bitRate]?.let { return it }
        val supported = matchingEncoderCapabilities().any { capabilities ->
            capabilities.audioCapabilities?.bitrateRange?.contains(bitRate) == true
        }
        codecCache[bitRate] = supported
        return supported
    }

    private fun matchingEncoderCapabilities(): Sequence<MediaCodecInfo.CodecCapabilities> =
        encoderCodecInfos.asSequence().mapNotNull { codecInfo ->
            val matchedMime = codecInfo.supportedTypes.firstOrNull {
                it.equals(mimeType, ignoreCase = true)
            } ?: return@mapNotNull null
            val capabilities = runCatching {
                codecInfo.getCapabilitiesForType(matchedMime)
            }.getOrNull() ?: return@mapNotNull null
            if (profile != null && capabilities.profileLevels.none { it.profile == profile }) {
                return@mapNotNull null
            }
            capabilities
        }

    companion object {
        // Snapshot encoder metadata once per process so UI selectors never re-scan MediaCodecList.
        private val encoderCodecInfos: List<MediaCodecInfo> by lazy {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { it.isEncoder }
        }
        private val supportedCache = ConcurrentHashMap<RecordingCodec, Boolean>()
        private val bitRateSupportCache = ConcurrentHashMap<RecordingCodec, ConcurrentHashMap<Int, Boolean>>()

        fun fromKey(key: String): RecordingCodec = entries.find { it.key == key } ?: OPUS
    }
}
