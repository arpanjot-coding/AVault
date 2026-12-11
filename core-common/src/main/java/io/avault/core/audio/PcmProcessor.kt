package io.avault.core.audio

import io.avault.bridge.model.RecordingPlan
import io.avault.core.logging.BridgeLogger
import java.nio.ByteBuffer

class PcmProcessor(
    private val plan: RecordingPlan
) {
    companion object {
        private const val TAG = "PcmProcessor"
    }

    private val vadDuckingProcessor: PcmVadDuckingProcessor by lazy { PcmVadDuckingProcessor() }

    fun process(
        primary: ByteBuffer,
        primaryBytes: Int,
        secondary: ByteBuffer?,
        secondaryBytes: Int,
        output: ByteBuffer
    ): Int {
        output.clear()

        if (secondary == null) {
            return copyMono(primary, primaryBytes, output)
        }

        val usableBytes = minOf(primaryBytes, secondaryBytes) and -AudioConfig.PCM_BYTES_PER_SAMPLE
        if (usableBytes <= 0) {
            BridgeLogger.v(TAG, "Usable bytes <= 0 ($usableBytes). Skipping.")
            return 0
        }

        vadDuckingProcessor.process(primary, secondary, usableBytes)
        return if (plan.isAudioChannelSplitEnabled) {
            interleaveStereo(primary, secondary, usableBytes, output)
        } else {
            mixMono(primary, secondary, usableBytes, output)
        }
    }

    internal fun copyMono(source: ByteBuffer, byteCount: Int, output: ByteBuffer): Int {
        if (byteCount <= 0) return 0
        require(byteCount <= source.remaining()) {
            "Primary buffer too small (${source.remaining()} < $byteCount) for mono PCM block."
        }
        val usableBytes = byteCount and -AudioConfig.PCM_BYTES_PER_SAMPLE
        if (usableBytes <= 0) return 0
        require(output.remaining() >= usableBytes) {
            "Output buffer too small (${output.remaining()} < $usableBytes) for mono PCM block."
        }
        val oldLimit = source.limit()
        val oldPosition = source.position()
        source.limit(oldPosition + usableBytes)
        try {
            output.put(source)
        } finally {
            source.limit(oldLimit)
            source.position(oldPosition)
        }
        return usableBytes
    }

    internal fun mixMono(primary: ByteBuffer, secondary: ByteBuffer, byteCount: Int, output: ByteBuffer): Int {
        require(output.remaining() >= byteCount) { "Output buffer too small for mono mix." }
        require(primary.remaining() >= byteCount) { "Primary buffer too small for mono mix." }
        require(secondary.remaining() >= byteCount) { "Secondary buffer too small for mono mix." }

        val shortCount = byteCount / AudioConfig.PCM_BYTES_PER_SAMPLE
        val primaryShorts = primary.asShortBuffer()
        val secondaryShorts = secondary.asShortBuffer()
        val outputShorts = output.asShortBuffer()

        for (i in 0 until shortCount) {
            val p = primaryShorts.get(i).toInt()
            val s = secondaryShorts.get(i).toInt()
            val mixed = if (p < 0 && s < 0) {
                (p + s) - ((p * s) / Short.MIN_VALUE.toInt())
            } else if (p > 0 && s > 0) {
                (p + s) - ((p * s) / Short.MAX_VALUE.toInt())
            } else {
                p + s
            }
            outputShorts.put(i, mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())
        }
        output.position(output.position() + byteCount)
        return byteCount
    }

    private fun interleaveStereo(primary: ByteBuffer, secondary: ByteBuffer, byteCount: Int, output: ByteBuffer): Int {
        require(byteCount >= 0) { "Byte count must be non-negative: $byteCount" }
        require(primary.remaining() >= byteCount) { "Primary buffer too small for stereo output." }
        require(secondary.remaining() >= byteCount) { "Secondary buffer too small for stereo output." }
        val outputBytes = byteCount * 2
        require(output.remaining() >= outputBytes) { "Output buffer too small for stereo output." }
        val shortCount = byteCount / AudioConfig.PCM_BYTES_PER_SAMPLE
        val primaryShorts = primary.asShortBuffer()
        val secondaryShorts = secondary.asShortBuffer()
        val outputShorts = output.asShortBuffer()

        for (i in 0 until shortCount) {
            val outIndex = i * 2
            outputShorts.put(outIndex, primaryShorts.get(i))
            outputShorts.put(outIndex + 1, secondaryShorts.get(i))
        }
        output.position(output.position() + outputBytes)
        return outputBytes
    }
}
