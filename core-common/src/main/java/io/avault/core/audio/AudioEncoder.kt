package io.avault.core.audio

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import io.avault.bridge.model.RecordingCodec
import io.avault.core.logging.BridgeLogger
import java.io.FileDescriptor
import java.nio.ByteBuffer

/**
 * Shared public-API MediaCodec + MediaMuxer audio encoder used by both :app fallback recording and :helper engine.
 */
class AudioEncoder(
    outputFileDescriptor: FileDescriptor,
    private val codec: RecordingCodec,
    private val channelCount: Int,
    private val bitrate: Int
) {
    companion object {
        private const val TAG = "AudioEncoder"
        private const val CODEC_TIMEOUT_US = 1_000L
        private const val MAX_CODEC_WAIT_NS = 3_000_000_000L
    }

    private var mediaCodec: MediaCodec? = null
    private var mediaMuxer: MediaMuxer? = null
    private val bufferInfo = MediaCodec.BufferInfo()

    private var codecStarted = false
    private var muxerStarted = false
    private var audioTrack = -1
    private var inputEnded = false

    @Volatile
    private var released = false

    init {
        require(channelCount == 1 || channelCount == 2) {
            "Unsupported audio channel count: $channelCount"
        }
        val minStereoBitRate = codec.minStereoBitRate
        if (channelCount == 2 && minStereoBitRate != null && bitrate < minStereoBitRate) {
            throw IllegalArgumentException(
                "Bitrate is too low to encode stereo audio with codec '${codec.name}'. Minimum: $minStereoBitRate bps."
            )
        }
        if (channelCount == 1 && codec.isStereoOnly) {
            throw IllegalArgumentException("Codec '${codec.name}' only supports stereo audio.")
        }

        try {
            val createdCodec = MediaCodec.createEncoderByType(codec.mimeType)
            mediaCodec = createdCodec
            mediaMuxer = MediaMuxer(outputFileDescriptor, codec.outputFormat)

            val format = MediaFormat.createAudioFormat(
                codec.mimeType,
                AudioConfig.SAMPLE_RATE,
                channelCount
            )
            format.setInteger(MediaFormat.KEY_BIT_RATE, bitrate)

            val maxInputBlockSize = (if (channelCount == 2) AudioConfig.STEREO_BLOCK_SIZE_BYTES else AudioConfig.BLOCK_SIZE_BYTES) * 2
            format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, maxInputBlockSize)
            codec.applyCodecFormat(format)

            runCatching {
                val codecCaps = createdCodec.codecInfo.getCapabilitiesForType(codec.mimeType)
                val encoderCaps = codecCaps.encoderCapabilities
                if (encoderCaps != null &&
                    encoderCaps.isBitrateModeSupported(MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_VBR)
                ) {
                    format.setInteger(
                        MediaFormat.KEY_BITRATE_MODE,
                        MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_VBR
                    )
                    BridgeLogger.d(TAG, "VBR encoding enabled for ${codec.key}")
                }
            }.onFailure {
                BridgeLogger.w(TAG, "Failed to query codec VBR capabilities. Continuing with default.", it)
            }

            createdCodec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            createdCodec.start()
            codecStarted = true
        } catch (t: Throwable) {
            release()
            throw t
        }
    }

    fun encode(pcm: ByteBuffer, presentationTimeUs: Long) {
        check(!released) { "AudioEncoder has already been released." }
        val codec = mediaCodec ?: throw IllegalStateException("AudioEncoder MediaCodec is not initialized.")
        val frameSize = channelCount * AudioConfig.PCM_BYTES_PER_SAMPLE
        var sourceOffset = 0

        while (pcm.hasRemaining() && !released) {
            drainOutput()
            val inputIndex = waitForInputBuffer()
            if (inputIndex < 0) break

            val inputBuffer = codec.getInputBuffer(inputIndex)
                ?: throw IllegalStateException("MediaCodec returned null input buffer.")
            inputBuffer.clear()

            val bytesToCopy = minOf(pcm.remaining(), inputBuffer.remaining())
            if (bytesToCopy == pcm.remaining()) {
                inputBuffer.put(pcm)
            } else {
                val oldLimit = pcm.limit()
                pcm.limit(pcm.position() + bytesToCopy)
                inputBuffer.put(pcm)
                pcm.limit(oldLimit)
            }

            val chunkFrameOffset = sourceOffset / frameSize
            val chunkPresentationTimeUs = presentationTimeUs + (chunkFrameOffset * 1_000_000L) / AudioConfig.SAMPLE_RATE

            codec.queueInputBuffer(inputIndex, 0, bytesToCopy, chunkPresentationTimeUs, 0)
            sourceOffset += bytesToCopy
        }
        drainOutput()
    }

    fun finish() {
        if (released || !codecStarted || inputEnded) return
        val codec = mediaCodec ?: return
        val inputIndex = waitForInputBuffer()
        if (inputIndex >= 0 && !released) {
            codec.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            inputEnded = true
            drainOutput(waitForEndOfStream = true)
        }
    }

    fun release() {
        if (released) return
        released = true

        val codec = mediaCodec
        mediaCodec = null
        if (codec != null) {
            runCatching { if (codecStarted) codec.stop() }.onFailure { BridgeLogger.w(TAG, "Failed to stop MediaCodec.", it) }
            runCatching { codec.release() }.onFailure { BridgeLogger.w(TAG, "Failed to release MediaCodec.", it) }
        }
        codecStarted = false

        val muxer = mediaMuxer
        mediaMuxer = null
        if (muxer != null) {
            runCatching { if (muxerStarted) muxer.stop() }.onFailure { BridgeLogger.w(TAG, "Failed to stop MediaMuxer.", it) }
            runCatching { muxer.release() }.onFailure { BridgeLogger.w(TAG, "Failed to release MediaMuxer.", it) }
        }
        muxerStarted = false
        audioTrack = -1
    }

    private fun waitForInputBuffer(): Int {
        val codec = mediaCodec ?: return -1
        val deadlineNs = System.nanoTime() + MAX_CODEC_WAIT_NS
        while (!released) {
            val inputIndex = codec.dequeueInputBuffer(CODEC_TIMEOUT_US)
            if (inputIndex >= 0) return inputIndex
            drainOutput()
            if (System.nanoTime() >= deadlineNs) {
                BridgeLogger.w(TAG, "Timed out waiting for MediaCodec input buffer.")
                return -1
            }
        }
        return -1
    }

    private fun drainOutput(waitForEndOfStream: Boolean = false) {
        val activeCodec = mediaCodec ?: return
        val activeMuxer = mediaMuxer ?: return
        val deadlineNs = if (waitForEndOfStream) System.nanoTime() + MAX_CODEC_WAIT_NS else 0L
        while (!released) {
            when (val outputIndex = activeCodec.dequeueOutputBuffer(bufferInfo, CODEC_TIMEOUT_US)) {
                MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!waitForEndOfStream) return
                    if (System.nanoTime() >= deadlineNs) {
                        BridgeLogger.w(TAG, "Timed out waiting for MediaCodec EOS.")
                        return
                    }
                }
                MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (muxerStarted) {
                        throw IllegalStateException("MediaCodec output format changed after MediaMuxer started.")
                    }
                    audioTrack = activeMuxer.addTrack(activeCodec.outputFormat)
                    activeMuxer.start()
                    muxerStarted = true
                    BridgeLogger.i(TAG, "MediaMuxer started. codec=${codec.key}, track=$audioTrack")
                }
                else -> {
                    if (outputIndex < 0) {
                        if (waitForEndOfStream && System.nanoTime() >= deadlineNs) {
                            BridgeLogger.w(TAG, "Timed out draining MediaCodec output before EOS.")
                            return
                        }
                        continue
                    }
                    try {
                        val outputBuffer = activeCodec.getOutputBuffer(outputIndex)
                        if (outputBuffer != null && bufferInfo.size > 0 &&
                            (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                        ) {
                            if (!muxerStarted || audioTrack < 0) {
                                throw IllegalStateException("Attempted to write encoded audio before MediaMuxer started.")
                            }
                            activeMuxer.writeSampleData(audioTrack, outputBuffer, bufferInfo)
                        }
                    } finally {
                        activeCodec.releaseOutputBuffer(outputIndex, false)
                    }
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                    if (waitForEndOfStream && System.nanoTime() >= deadlineNs) {
                        BridgeLogger.w(TAG, "Timed out waiting for MediaCodec EOS flag.")
                        return
                    }
                }
            }
        }
    }
}
