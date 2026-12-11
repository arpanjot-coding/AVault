package io.avault.core.audio

import io.avault.bridge.model.CapturePlan
import io.avault.bridge.model.RecordingCodec
import io.avault.bridge.model.RecordingPlan
import io.avault.core.logging.BridgeLogger
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class RecordingAudioPipelineTest {

    private val monoPlan = RecordingPlan(
        primary = CapturePlan.AudioRecord(1),
        secondary = null,
        isAudioChannelSplitEnabled = false,
        codec = RecordingCodec.OPUS,
        bitrate = 16_000
    )

    @Before
    fun setUp() {
        BridgeLogger.sink = object : BridgeLogger.Sink {
            override fun log(level: String, tag: String, message: String, throwable: Throwable?) = Unit
        }
    }

    @After
    fun tearDown() {
        BridgeLogger.sink = null
    }

    @Test
    fun recordingClock_computesContiguousPts() {
        val clock = RecordingClock()
        assertEquals(0L, clock.currentPresentationTimeUs())
        clock.advance(AudioConfig.BLOCK_SAMPLE_COUNT.toLong())
        assertEquals(20_000L, clock.currentPresentationTimeUs())
        clock.advance(AudioConfig.BLOCK_SAMPLE_COUNT.toLong())
        assertEquals(40_000L, clock.currentPresentationTimeUs())
        clock.reset()
        assertEquals(0L, clock.currentPresentationTimeUs())
    }

    @Test
    fun pcmProcessor_copiesMonoAndInterleavesStereo() {
        val monoPlan = RecordingPlan(
            primary = CapturePlan.AudioRecord(1),
            secondary = null,
            isAudioChannelSplitEnabled = false,
            codec = RecordingCodec.OPUS,
            bitrate = 16_000
        )
        val monoInput = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder())
        monoInput.asShortBuffer().put(shortArrayOf(100, -200, 300, -400))
        val monoOutput = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder())

        val monoBytes = PcmProcessor(monoPlan).process(monoInput, 8, null, 0, monoOutput)
        assertEquals(8, monoBytes)
        monoOutput.flip()
        val outShorts = ShortArray(4)
        monoOutput.asShortBuffer().get(outShorts)
        assertEquals(100, outShorts[0].toInt())
        assertEquals(-400, outShorts[3].toInt())

        val stereoPlan = monoPlan.copy(
            secondary = CapturePlan.AudioRecord(1),
            isAudioChannelSplitEnabled = true
        )
        val primaryBuf = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())
        val secondaryBuf = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())
        repeat(AudioConfig.BLOCK_SAMPLE_COUNT) { idx ->
            primaryBuf.putShort((idx % 1000).toShort())
            secondaryBuf.putShort((-(idx % 1000)).toShort())
        }
        primaryBuf.flip()
        secondaryBuf.flip()

        val stereoOut = ByteBuffer.allocateDirect(AudioConfig.STEREO_BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())
        val stereoBytes = PcmProcessor(stereoPlan).process(
            primaryBuf, AudioConfig.BLOCK_SIZE_BYTES,
            secondaryBuf, AudioConfig.BLOCK_SIZE_BYTES,
            stereoOut
        )
        assertEquals(AudioConfig.STEREO_BLOCK_SIZE_BYTES, stereoBytes)
    }

    @Test
    fun pcmProcessor_copyMono_preservesLimitAndRoundsToSampleBoundary() {
        val processor = PcmProcessor(monoPlan)
        val source = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder())
        source.asShortBuffer().put(shortArrayOf(100, -200, 300, -400, 500, 600, 700, 800))
        source.position(2)
        source.limit(10)

        val output = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder())
        val copiedBytes = processor.process(source, 5, null, 0, output)

        assertEquals(4, copiedBytes)
        assertEquals(2, source.position())
        assertEquals(10, source.limit())
        output.flip()
        val copiedShorts = ShortArray(2)
        output.asShortBuffer().get(copiedShorts)
        assertEquals(-200, copiedShorts[0].toInt())
        assertEquals(300, copiedShorts[1].toInt())

        assertEquals(0, processor.copyMono(source, 0, output))
        assertEquals(0, processor.copyMono(source, 1, output))
        assertEquals(2, source.position())
        assertEquals(10, source.limit())
    }

    @Test
    fun pcmProcessor_copyMono_rejectsInvalidSizesWithoutExpandingLimit() {
        val processor = PcmProcessor(monoPlan)
        val source = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder())
        source.asShortBuffer().put(shortArrayOf(11, 22, 33, 44, 999, 999, 999, 999))
        source.position(0)
        source.limit(8)

        val output = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder())
        assertThrows(IllegalArgumentException::class.java) {
            processor.process(source, 12, null, 0, output)
        }
        assertEquals(0, source.position())
        assertEquals(8, source.limit())

        val tinyOutput = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder())
        assertThrows(IllegalArgumentException::class.java) {
            processor.copyMono(source, 8, tinyOutput)
        }
        assertEquals(0, source.position())
        assertEquals(8, source.limit())
    }

    @Test
    fun pcmProcessor_mixMono_saturatesWithoutWrapAround() {
        val mixPlan = monoPlan.copy(
            secondary = CapturePlan.AudioRecord(1),
            isAudioChannelSplitEnabled = false
        )
        val processor = PcmProcessor(mixPlan)
        val primary = ByteBuffer.allocateDirect(10).order(ByteOrder.nativeOrder())
        val secondary = ByteBuffer.allocateDirect(10).order(ByteOrder.nativeOrder())
        primary.asShortBuffer().put(shortArrayOf(Short.MAX_VALUE, Short.MIN_VALUE, 20_000, -20_000, Short.MAX_VALUE))
        secondary.asShortBuffer().put(shortArrayOf(Short.MAX_VALUE, Short.MIN_VALUE, 20_000, -20_000, Short.MIN_VALUE))

        val directOut = ByteBuffer.allocateDirect(10).order(ByteOrder.nativeOrder())
        val mixedBytes = processor.mixMono(primary, secondary, 10, directOut)
        assertEquals(10, mixedBytes)

        directOut.flip()
        val mixedShorts = ShortArray(5)
        directOut.asShortBuffer().get(mixedShorts)
        assertEquals(Short.MAX_VALUE.toInt(), mixedShorts[0].toInt())
        assertEquals(Short.MIN_VALUE.toInt(), mixedShorts[1].toInt())
        assertEquals(27_793, mixedShorts[2].toInt())
        assertEquals(-27_793, mixedShorts[3].toInt())
        assertEquals(-1, mixedShorts[4].toInt())

        val processOut = ByteBuffer.allocateDirect(10).order(ByteOrder.nativeOrder())
        val processedBytes = processor.process(primary, 10, secondary, 10, processOut)
        assertEquals(10, processedBytes)
        processOut.flip()
        val processedShorts = ShortArray(5)
        processOut.asShortBuffer().get(processedShorts)
        assertTrue("Positive peak should stay positive without wrapping: ${processedShorts[0]}", processedShorts[0] > 20_000)
        assertTrue("Negative peak should stay negative without wrapping: ${processedShorts[1]}", processedShorts[1] < -20_000)
    }

    @Test
    fun pcmVadDuckingProcessor_zeroAndOneByteCalls_avoidNaNPoisoning() {
        val vad = PcmVadDuckingProcessor()
        val primary = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder())
        val secondary = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder())
        val pattern = shortArrayOf(1200, -1200, 1200, -1200)
        primary.asShortBuffer().put(pattern)
        secondary.asShortBuffer().put(pattern)

        vad.process(primary, secondary, 0)
        vad.process(primary, secondary, 1)
        vad.process(primary, secondary, -2)

        assertEquals(1200, primary.asShortBuffer().get(0).toInt())
        assertEquals(-1200, secondary.asShortBuffer().get(1).toInt())

        vad.process(primary, secondary, 8)
        val pAfter = ShortArray(4).also { primary.asShortBuffer().get(it) }
        val sAfter = ShortArray(4).also { secondary.asShortBuffer().get(it) }
        assertTrue("Expected non-zero positive sample after zero/one-byte calls, got ${pAfter[0]}", pAfter[0] > 0)
        assertTrue("Expected non-zero negative sample after zero/one-byte calls, got ${pAfter[1]}", pAfter[1] < 0)
        assertTrue("Expected non-zero positive secondary sample, got ${sAfter[0]}", sAfter[0] > 0)
        assertTrue("Expected non-zero negative secondary sample, got ${sAfter[1]}", sAfter[1] < 0)

        vad.process(primary, secondary, 0)
        vad.process(primary, secondary, 1)
        primary.asShortBuffer().put(pattern)
        secondary.asShortBuffer().put(pattern)
        vad.process(primary, secondary, 8)
        assertTrue("Post-frame zero/one-byte calls must not poison gain math", primary.asShortBuffer().get(0) > 0)

        assertThrows(IllegalArgumentException::class.java) {
            vad.process(primary, secondary, 12)
        }
    }

    @Test
    fun pcmVadDuckingProcessor_ducksSecondaryDuringPrimarySpeechAndReleases() {
        val vad = PcmVadDuckingProcessor()
        val primary = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())
        val secondary = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())

        fun fillConstant(buffer: ByteBuffer, value: Short) {
            buffer.clear()
            val shorts = buffer.asShortBuffer()
            for (i in 0 until AudioConfig.BLOCK_SAMPLE_COUNT) {
                shorts.put(i, value)
            }
        }

        // Phase 1: primary speaks loudly while secondary stays below noise floor -> secondary is ducked toward 0.45x.
        fillConstant(primary, 10_000)
        fillConstant(secondary, 50)
        vad.process(primary, secondary, AudioConfig.BLOCK_SIZE_BYTES)
        val attackStart = secondary.asShortBuffer().get(0).toInt()
        val attackEnd = secondary.asShortBuffer().get(AudioConfig.BLOCK_SAMPLE_COUNT - 1).toInt()
        assertTrue("Ducking attack should reduce gain across block ($attackStart -> $attackEnd)", attackEnd < attackStart)

        fillConstant(primary, 10_000)
        fillConstant(secondary, 50)
        vad.process(primary, secondary, AudioConfig.BLOCK_SIZE_BYTES)
        val heldSample = secondary.asShortBuffer().get(AudioConfig.BLOCK_SAMPLE_COUNT - 1).toInt()
        assertEquals(22, heldSample)

        // Phase 2: primary goes silent while secondary speaks at TARGET_RMS (2500) -> secondary releases back to 1.0x.
        fillConstant(primary, 0)
        fillConstant(secondary, 2500)
        vad.process(primary, secondary, AudioConfig.BLOCK_SIZE_BYTES)
        val releaseStart = secondary.asShortBuffer().get(0).toInt()
        assertTrue("Secondary should start release from ducked gain (< 1500), got $releaseStart", releaseStart < 1500)

        repeat(11) {
            fillConstant(primary, 0)
            fillConstant(secondary, 2500)
            vad.process(primary, secondary, AudioConfig.BLOCK_SIZE_BYTES)
        }
        val releasedEnd = secondary.asShortBuffer().get(AudioConfig.BLOCK_SAMPLE_COUNT - 1).toInt()
        assertTrue("Secondary should recover to full gain (>= 2450) after release, got $releasedEnd", releasedEnd >= 2450)
    }
}
