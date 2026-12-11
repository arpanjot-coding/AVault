package io.avault.core.audio

import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.sqrt

class PcmVadDuckingProcessor {
    companion object {
        private const val TARGET_RMS = 2500f
        private const val MIN_AGC_GAIN = 0.4f
        private const val MAX_AGC_GAIN = 8.0f
        private const val AGC_ATTACK_RATE = 0.04f
        private const val AGC_RELEASE_RATE = 0.004f
        private const val TRANSIENT_THRESHOLD = 1.0f
        private const val TRANSIENT_SLEW_RATE = 0.5f

        private const val TARGET_DUCKING_MULTIPLIER = 0.45f
        private const val BASE_NOISE_FLOOR = 55f
        private const val SNR_VOICE_THRESHOLD = 1.5f
        private const val NOISE_ADAPTATION_UP = 0.005f
        private const val NOISE_ADAPTATION_DOWN = 0.1f

        private const val ATTACK_MS = 20
        private const val HOLD_MS = 400
        private const val RELEASE_MS = 200

        private const val ATTACK_SAMPLES = (ATTACK_MS * AudioConfig.SAMPLE_RATE) / 1000
        private const val HOLD_SAMPLES = (HOLD_MS * AudioConfig.SAMPLE_RATE) / 1000
        private const val RELEASE_SAMPLES = (RELEASE_MS * AudioConfig.SAMPLE_RATE) / 1000
        private const val ATTACK_STEP = (1.0f - TARGET_DUCKING_MULTIPLIER) / ATTACK_SAMPLES
        private const val RELEASE_STEP = (1.0f - TARGET_DUCKING_MULTIPLIER) / RELEASE_SAMPLES
    }

    private enum class DuckingState { IDLE, ATTACK, HOLD, RELEASE }

    private class StreamState {
        var backgroundNoiseRms = BASE_NOISE_FLOOR
        var vadActive = false
        var targetAgcGain = 1.0f
        var currentAgcGain = 1.0f
        var state = DuckingState.IDLE
        var currentDuckingMultiplier = 1.0f
        var holdCounter = 0

        fun updateVad(rms: Float) {
            backgroundNoiseRms = if (rms > backgroundNoiseRms) {
                backgroundNoiseRms + (rms - backgroundNoiseRms) * NOISE_ADAPTATION_UP
            } else {
                backgroundNoiseRms + (rms - backgroundNoiseRms) * NOISE_ADAPTATION_DOWN
            }
            backgroundNoiseRms = max(backgroundNoiseRms, BASE_NOISE_FLOOR)
            val snr = rms / backgroundNoiseRms
            vadActive = snr > SNR_VOICE_THRESHOLD && rms > BASE_NOISE_FLOOR
        }

        fun updateAgcTarget(rms: Float) {
            targetAgcGain = if (rms > BASE_NOISE_FLOOR) {
                (TARGET_RMS / rms).coerceIn(MIN_AGC_GAIN, MAX_AGC_GAIN)
            } else {
                1.0f
            }
        }
    }

    private val primaryState = StreamState()
    private val secondaryState = StreamState()

    fun process(primary: ByteBuffer, secondary: ByteBuffer, byteCount: Int) {
        if (byteCount < AudioConfig.PCM_BYTES_PER_SAMPLE) return
        require(primary.remaining() >= byteCount) { "Primary buffer is too small for $byteCount bytes." }
        require(secondary.remaining() >= byteCount) { "Secondary buffer is too small for $byteCount bytes." }
        val sampleCount = byteCount / AudioConfig.PCM_BYTES_PER_SAMPLE
        if (sampleCount <= 0) return

        val primaryShorts = primary.asShortBuffer()
        val secondaryShorts = secondary.asShortBuffer()

        var primarySumSquares = 0L
        var secondarySumSquares = 0L
        for (i in 0 until sampleCount) {
            val pSample = primaryShorts.get(i).toLong()
            val sSample = secondaryShorts.get(i).toLong()
            primarySumSquares += pSample * pSample
            secondarySumSquares += sSample * sSample
        }
        val primaryRms = sqrt((primarySumSquares / sampleCount.toDouble())).toFloat()
        val secondaryRms = sqrt((secondarySumSquares / sampleCount.toDouble())).toFloat()

        primaryState.updateVad(primaryRms)
        secondaryState.updateVad(secondaryRms)
        primaryState.updateAgcTarget(primaryRms)
        secondaryState.updateAgcTarget(secondaryRms)

        val primaryDuckRequested = secondaryState.vadActive && !primaryState.vadActive
        val secondaryDuckRequested = primaryState.vadActive && !secondaryState.vadActive
        val primaryForceRelease = primaryState.vadActive
        val secondaryForceRelease = secondaryState.vadActive

        for (i in 0 until sampleCount) {
            processStreamSample(primaryState, primaryShorts, i, primaryDuckRequested, primaryForceRelease)
            processStreamSample(secondaryState, secondaryShorts, i, secondaryDuckRequested, secondaryForceRelease)
        }
    }

    private fun processStreamSample(
        stream: StreamState,
        shorts: java.nio.ShortBuffer,
        index: Int,
        duckRequested: Boolean,
        forceRelease: Boolean
    ) {
        processDuckingState(stream, duckRequested, forceRelease)
        val agcSlew = if (stream.targetAgcGain < stream.currentAgcGain) {
            if (stream.currentAgcGain - stream.targetAgcGain > TRANSIENT_THRESHOLD) TRANSIENT_SLEW_RATE else AGC_ATTACK_RATE
        } else {
            AGC_RELEASE_RATE
        }
        stream.currentAgcGain += (stream.targetAgcGain - stream.currentAgcGain) * agcSlew
        val multiplier = stream.currentAgcGain * stream.currentDuckingMultiplier
        val adjusted = (shorts.get(index).toInt() * multiplier).toInt()
        shorts.put(index, adjusted.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())
    }

    private fun processDuckingState(stream: StreamState, duckRequest: Boolean, forceRelease: Boolean) {
        if (forceRelease) {
            if (stream.state == DuckingState.ATTACK || stream.state == DuckingState.HOLD) {
                stream.state = DuckingState.RELEASE
            }
        } else if (duckRequest) {
            if (stream.state == DuckingState.IDLE || stream.state == DuckingState.RELEASE) {
                stream.state = DuckingState.ATTACK
            } else if (stream.state == DuckingState.HOLD) {
                stream.holdCounter = HOLD_SAMPLES
            }
        }

        when (stream.state) {
            DuckingState.IDLE -> stream.currentDuckingMultiplier = 1.0f
            DuckingState.ATTACK -> {
                stream.currentDuckingMultiplier -= ATTACK_STEP
                if (stream.currentDuckingMultiplier <= TARGET_DUCKING_MULTIPLIER) {
                    stream.currentDuckingMultiplier = TARGET_DUCKING_MULTIPLIER
                    stream.state = DuckingState.HOLD
                    stream.holdCounter = HOLD_SAMPLES
                }
            }
            DuckingState.HOLD -> {
                stream.currentDuckingMultiplier = TARGET_DUCKING_MULTIPLIER
                if (!duckRequest) {
                    stream.holdCounter--
                    if (stream.holdCounter <= 0) stream.state = DuckingState.RELEASE
                } else {
                    stream.holdCounter = HOLD_SAMPLES
                }
            }
            DuckingState.RELEASE -> {
                stream.currentDuckingMultiplier += RELEASE_STEP
                if (stream.currentDuckingMultiplier >= 1.0f) {
                    stream.currentDuckingMultiplier = 1.0f
                    stream.state = DuckingState.IDLE
                }
            }
        }
    }
}
