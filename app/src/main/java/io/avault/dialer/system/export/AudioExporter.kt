package io.avault.dialer.system.export

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.SystemClock
import io.avault.dialer.data.recording.RecordingAudioCheck
import kotlinx.coroutines.CancellationException
import io.avault.dialer.system.security.VaultEncryptionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

enum class AudioExportFormat { ORIGINAL, MP3, WAV }

data class AudioExport(val file: File, val mimeType: String)

/** Creates an explicit plaintext export. Never modifies or shares the vault source. */
object AudioExporter {
    private val processId = UUID.randomUUID().toString()

    /** Call off the main thread on app startup as well as before an export. */
    fun cleanupExpiredExports(context: Context) {
        // A killed process can leave decrypted inputs and unfinished transcodes.
        // These were never shared, so they need no 24-hour recipient grace period.
        File(context.cacheDir, "export_work").listFiles()?.filter { it.name != processId }
            ?.forEach { it.deleteRecursively() }
        val cutoff = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        File(context.cacheDir, "shared_audio").listFiles()?.filter {
            it.lastModified() < cutoff || File(it, "source.audio").isFile
        }
            ?.forEach { if (it.isDirectory) it.deleteRecursively() else it.delete() }
    }

    suspend fun prepare(context: Context, source: File, format: AudioExportFormat): AudioExport {
        var ownedDirectory: File? = null
        return try {
            withContext(Dispatchers.IO) {
                require(source.isFile && source.length() > 0) { "Recording is missing" }
                val parent = File(context.cacheDir, "shared_audio").apply { mkdirs() }
                // Completed shares outlive the chooser so recipients can read their grant.
                cleanupExpiredExports(context)
                val id = UUID.randomUUID().toString()
                val directory = File(context.cacheDir, "export_work/$processId/$id").apply { check(mkdirs()) }
                ownedDirectory = directory
                val encrypted = source.extension.equals(VaultEncryptionManager.VAULT_EXTENSION, true) || VaultEncryptionManager.isEncrypted(source)
                val plain = if (encrypted) File(directory, "source.audio") else source
                if (encrypted) check(VaultEncryptionManager.decryptFile(source, plain)) { "Recording could not be decrypted" }
                currentCoroutineContext().ensureActive()
                val (extension, mime) = when (format) {
                    AudioExportFormat.ORIGINAL -> originalFormat(plain)
                    AudioExportFormat.MP3 -> "mp3" to "audio/mpeg"
                    AudioExportFormat.WAV -> "wav" to "audio/wav"
                }
                val audioName = if (source.extension.equals(VaultEncryptionManager.VAULT_EXTENSION, true)) source.nameWithoutExtension else source.name
                val knownExtensions = setOf("ogg", "opus", "m4a", "aac", "mp3", "wav", "flac", "3gp", "amr", "awb")
                val stem = if (File(audioName).extension.lowercase(java.util.Locale.ROOT) in knownExtensions) audioName.substringBeforeLast('.') else audioName
                val output = File(directory, "${stem.ifBlank { "recording" }}.$extension")
                if (format == AudioExportFormat.ORIGINAL) {
                    plain.inputStream().use { input -> output.outputStream().use { out ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            out.write(buffer, 0, count)
                        }
                    } }
                } else transcode(plain, output, format)
                currentCoroutineContext().ensureActive()
                check(output.length() > 0) { "Export was empty" }
                if (encrypted) check(plain.delete()) { "Could not remove temporary export input" }
                // FileProvider must see only a completed output, never source.audio.
                val published = File(parent, id)
                check(directory.renameTo(published)) { "Could not publish completed export" }
                ownedDirectory = published
                AudioExport(File(published, output.name), mime)
            }
        } catch (error: Throwable) {
            // withContext has prompt cancellation: its completed result may never reach the caller.
            withContext(NonCancellable + Dispatchers.IO) { ownedDirectory?.deleteRecursively() }
            throw error
        }
    }

    private fun originalFormat(file: File): Pair<String, String> {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(file.absolutePath)
            val mime = (0 until extractor.trackCount).map { extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME).orEmpty() }
                .first { it.startsWith("audio/") }
            val header = ByteArray(12)
            file.inputStream().use { it.read(header) }
            val signature = header.toString(Charsets.ISO_8859_1)
            // A codec may live in several containers. Preserve the container, not just its track MIME.
            return when {
                signature.startsWith("OggS") -> "ogg" to "audio/ogg"
                signature.startsWith("RIFF") && signature.substring(8, 12) == "WAVE" -> "wav" to "audio/wav"
                signature.startsWith("fLaC") -> "flac" to "audio/flac"
                signature.substring(4, 8) == "ftyp" -> {
                    if (signature.substring(8, 12).startsWith("3g")) "3gp" to "audio/3gpp"
                    else "m4a" to "audio/mp4"
                }
                mime == MediaFormat.MIMETYPE_AUDIO_AAC && header[0].toInt() and 0xff == 0xff && header[1].toInt() and 0xf6 == 0xf0 -> "aac" to "audio/aac"
                mime == MediaFormat.MIMETYPE_AUDIO_MPEG -> "mp3" to "audio/mpeg"
                signature.startsWith("#!AMR-WB") -> "awb" to "audio/amr-wb"
                signature.startsWith("#!AMR") -> "amr" to "audio/amr"
                else -> error("Unsupported recording format")
            }
        } finally { extractor.release() }
    }

    private suspend fun transcode(source: File, destination: File, target: AudioExportFormat) {
        var sink: PcmSink? = null
        try {
            decodePcm(source, onFormat = { rate, channels ->
                check(sink == null) { "Audio format changed during export" }
                sink = PcmSink(destination, target, rate, channels)
            }) { block ->
                checkNotNull(sink).write(block)
                true
            }
            checkNotNull(sink).finish()
        } finally {
            sink?.close()
        }
    }

    /** Check the finalised private file without allocating another plaintext copy. */
    suspend fun checkRecording(source: File): RecordingAudioCheck {
        var samplesSeen = false
        var hasSignal = false
        return try {
            val complete = decodePcm(source, SystemClock.elapsedRealtime() + 1_000, { _, _ -> }) { block ->
                val pcm = block.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                samplesSeen = samplesSeen || pcm.hasRemaining()
                while (pcm.hasRemaining() && !hasSignal) {
                    hasSignal = kotlin.math.abs(pcm.get().toInt()) > 8
                }
                !hasSignal
            }
            when {
                hasSignal -> RecordingAudioCheck.SIGNAL
                !samplesSeen -> RecordingAudioCheck.UNVERIFIED
                complete -> RecordingAudioCheck.SILENT
                else -> RecordingAudioCheck.QUIET_SAMPLE
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            RecordingAudioCheck.UNVERIFIED
        }
    }

    private suspend fun decodePcm(
        source: File,
        deadlineMs: Long = Long.MAX_VALUE,
        onFormat: (Int, Int) -> Unit,
        onSamples: (ByteBuffer) -> Boolean,
    ): Boolean {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        try {
            extractor.setDataSource(source.absolutePath)
            val track = (0 until extractor.trackCount).first {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            }
            extractor.selectTrack(track)
            val format = extractor.getTrackFormat(track)
            format.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
            val codec = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
            decoder = codec
            codec.configure(format, null, null, 0)
            codec.start()
            var inputEnded = false
            var outputEnded = false
            var lastProgress = android.os.SystemClock.elapsedRealtime()
            val info = MediaCodec.BufferInfo()
            while (!outputEnded) {
                currentCoroutineContext().ensureActive()
                if (SystemClock.elapsedRealtime() >= deadlineMs) return false
                check(android.os.SystemClock.elapsedRealtime() - lastProgress < 30_000) { "Audio decoder stopped responding" }
                if (!inputEnded) {
                    val index = codec.dequeueInputBuffer(10_000)
                    if (index >= 0) {
                        val input = codec.getInputBuffer(index)!!
                        val size = extractor.readSampleData(input, 0)
                        if (size < 0) {
                            codec.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputEnded = true
                        } else {
                            codec.queueInputBuffer(index, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                        lastProgress = android.os.SystemClock.elapsedRealtime()
                    }
                }
                val index = codec.dequeueOutputBuffer(info, 10_000)
                when {
                    index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val output = codec.outputFormat
                        check(!output.containsKey(MediaFormat.KEY_PCM_ENCODING) || output.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_16BIT) { "Unsupported PCM encoding" }
                        onFormat(output.getInteger(MediaFormat.KEY_SAMPLE_RATE), output.getInteger(MediaFormat.KEY_CHANNEL_COUNT))
                    }
                    index >= 0 -> {
                        if (info.size > 0) {
                            val output = codec.getOutputBuffer(index)!!
                            output.position(info.offset)
                            output.limit(info.offset + info.size)
                            if (!onSamples(output.slice())) {
                                codec.releaseOutputBuffer(index, false)
                                return false
                            }
                        }
                        outputEnded = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                        codec.releaseOutputBuffer(index, false)
                        lastProgress = android.os.SystemClock.elapsedRealtime()
                    }
                }
            }
            return true
        } finally {
            runCatching { decoder?.stop() }
            decoder?.release()
            extractor.release()
        }
    }

    private class PcmSink(file: File, private val format: AudioExportFormat, private val sampleRate: Int, private val channels: Int) : AutoCloseable {
        private val output = RandomAccessFile(file, "rw")
        private val stream = object : java.io.OutputStream() {
            override fun write(value: Int) = output.write(value)
            override fun write(bytes: ByteArray, offset: Int, count: Int) = output.write(bytes, offset, count)
        }
        private var mp3: Mp3Encoder? = null
        private var samplesBytes = 0L
        init {
            try {
                require(channels in 1..2)
                if (format == AudioExportFormat.MP3) mp3 = Mp3Encoder(sampleRate, channels, stream)
                if (format == AudioExportFormat.WAV) output.write(ByteArray(44))
            } catch (error: Throwable) {
                output.close()
                throw error
            }
        }
        fun write(buffer: ByteBuffer) {
            val encoder = mp3
            if (encoder != null) encoder.write(buffer) else {
                val bytes = ByteArray(buffer.remaining())
                buffer.get(bytes)
                samplesBytes += bytes.size
                check(samplesBytes <= 0xffff_ffffL - 36) { "WAV exceeds 4 GB limit" }
                output.write(bytes)
            }
        }
        fun finish() {
            val encoder = mp3
            if (encoder != null) encoder.finish() else {
                check(samplesBytes > 0)
                val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
                header.put("RIFF".toByteArray()).putInt((samplesBytes + 36).toInt()).put("WAVEfmt ".toByteArray())
                header.putInt(16).putShort(1).putShort(channels.toShort()).putInt(sampleRate)
                header.putInt(sampleRate * channels * 2).putShort((channels * 2).toShort()).putShort(16)
                header.put("data".toByteArray()).putInt(samplesBytes.toInt())
                output.seek(0)
                output.write(header.array())
            }
            output.fd.sync()
        }
        override fun close() { try { mp3?.close() } finally { output.close() } }
    }
}
