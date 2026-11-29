package com.kitsumed.shizucallrecorder.system.export

import de.sciss.jump3r.mp3.*
import de.sciss.jump3r.mpg.Common
import de.sciss.jump3r.mpg.Interface
import de.sciss.jump3r.mpg.MPGLib
import java.io.Closeable
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Android PCM adapter for the LGPL Jump3r/LAME codec, without Java Sound dependencies. */
internal class Mp3Encoder(sampleRate: Int, private val channels: Int, private val output: OutputStream) : Closeable {
    private val lame = Lame()
    private val flags: LameGlobalFlags
    private val encoded = ByteArray(32 * 1024)

    init {
        require(channels in 1..2)
        val gain = GainAnalysis()
        val bits = BitStream()
        val presets = Presets()
        val quantizePrivate = QuantizePVT()
        val quantize = Quantize()
        val vbr = VBRTag()
        val version = Version()
        val tags = ID3Tag()
        val reservoir = Reservoir()
        val takehiro = Takehiro()
        val decoder = MPGLib()
        val decoderInterface = Interface()
        val common = Common()
        lame.setModules(gain, bits, presets, quantizePrivate, quantize, vbr, version, tags, decoder)
        bits.setModules(gain, decoder, version, vbr)
        tags.setModules(bits, version)
        presets.setModules(lame)
        quantize.setModules(bits, reservoir, quantizePrivate, takehiro)
        quantizePrivate.setModules(takehiro, reservoir, lame.enc.psy)
        reservoir.setModules(bits)
        takehiro.setModules(quantizePrivate)
        vbr.setModules(lame, bits, version)
        decoder.setModules(decoderInterface, common)
        decoderInterface.setModules(vbr, common)
        flags = lame.lame_init().apply {
            num_channels = channels
            in_samplerate = sampleRate
            out_samplerate = sampleRate
            mode = if (channels == 1) MPEGMode.MONO else MPEGMode.JOINT_STEREO
            brate = if (sampleRate < 32000) 64 else 128
            quality = 5
            bWriteVbrTag = false
            write_id3tag_automatic = false
        }
        check(lame.lame_init_params(flags) >= 0) { "MP3 encoder initialization failed" }
    }

    fun write(pcm: ByteBuffer) {
        pcm.order(ByteOrder.LITTLE_ENDIAN)
        // Keep bounded chunks independently of a device decoder's output buffer size.
        while (pcm.remaining() >= channels * 2) {
            val frames = minOf(pcm.remaining() / (channels * 2), 4096)
            val left = IntArray(frames)
            val right = IntArray(frames)
            repeat(frames) { i ->
                left[i] = pcm.short.toInt() shl 16
                right[i] = if (channels == 2) pcm.short.toInt() shl 16 else left[i]
            }
            val count = lame.lame_encode_buffer_int(flags, left, right, frames, encoded, 0, encoded.size)
            check(count >= 0) { "MP3 encoding failed" }
            output.write(encoded, 0, count)
        }
    }

    fun finish() {
        val count = lame.lame_encode_flush(flags, encoded, 0, encoded.size)
        check(count >= 0) { "MP3 finalization failed" }
        output.write(encoded, 0, count)
    }

    override fun close() { lame.lame_close(flags) }
}
