package io.avault.core.audio

class RecordingClock {
    private var processedFrames = 0L

    fun currentPresentationTimeUs(): Long =
        (processedFrames * 1_000_000L) / AudioConfig.SAMPLE_RATE

    fun advance(frameCount: Long) {
        require(frameCount >= 0) { "frameCount must not be negative." }
        processedFrames += frameCount
    }

    fun reset() {
        processedFrames = 0L
    }
}
