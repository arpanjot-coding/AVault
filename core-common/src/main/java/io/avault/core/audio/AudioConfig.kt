package io.avault.core.audio

import android.media.AudioFormat
import androidx.annotation.IntDef
import io.avault.core.BuildConfig

@Retention(AnnotationRetention.SOURCE)
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.VALUE_PARAMETER,
)
@IntDef(AudioFormat.ENCODING_PCM_16BIT)
annotation class PcmEncoding

object AudioConfig {
    const val SAMPLE_RATE = 16_000
    const val CAPTURE_CHANNEL_COUNT = 1
    const val CAPTURE_CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
    @field:PcmEncoding
    const val PCM_ENCODING = AudioFormat.ENCODING_PCM_16BIT
    const val PCM_BYTES_PER_SAMPLE = 2
    const val BLOCK_DURATION_MS = 20
    const val BLOCK_SAMPLE_COUNT = SAMPLE_RATE * BLOCK_DURATION_MS / 1_000
    const val BLOCK_SIZE_BYTES = BLOCK_SAMPLE_COUNT * PCM_BYTES_PER_SAMPLE
    const val STEREO_BLOCK_SIZE_BYTES = BLOCK_SIZE_BYTES * 2
    val LOG_INTERVAL_BLOCKS = if (BuildConfig.DEBUG) 50L else 500L
    const val ZERO_READ_WARNING_INTERVAL = 50L
}
