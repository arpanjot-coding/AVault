/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.system.playback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import io.avault.dialer.R
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.system.security.VaultEncryptionManager
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class PlaybackUiState(
    val activeEntryId: String? = null,
    val title: String = "",
    val subtitle: String = "",
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val speed: Float = 1.0f,
    val errorMessage: String? = null,
)

/** Each preparation owns only its own plaintext file and unadopted player. */
internal class PendingPlayback<T : Any>(private val release: (T) -> Unit) : AutoCloseable {
    var temporaryFile: File? = null
    var player: T? = null

    fun handoff() {
        player = null
        temporaryFile = null
    }

    override fun close() {
        player?.let { runCatching { release(it) } }
        temporaryFile?.let { runCatching { it.delete() } }
        handoff()
    }
}

/**
 * Manages secure temporary decryption and inline MediaPlayer playback for encrypted
 * AVault recordings across Recents, Contacts, and Vault tabs.
 */
class PlaybackController private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager: AudioManager? by lazy {
        appContext.getSystemService(AudioManager::class.java)
    }

    private var mediaPlayer: MediaPlayer? = null
    private var loadJob: Job? = null
    private var progressJob: Job? = null
    private var currentTempFile: File? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private fun onFocusChanged(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> stopAndClose()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pause()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                runCatching { mediaPlayer?.setVolume(0.25f, 0.25f) }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching { mediaPlayer?.setVolume(1.0f, 1.0f) }
            }
        }
    }

    fun togglePlay(entry: CallLogEntry) {
        if (!entry.hasSavedAudio) return
        val current = _state.value
        if (current.activeEntryId == entry.id && current.isPreparing) return
        if (current.activeEntryId == entry.id && mediaPlayer != null) {
            if (current.isPlaying) pause() else resume()
            return
        }
        startNewPlayback(entry)
    }

    private fun startNewPlayback(entry: CallLogEntry) {
        releasePlayerInternal()
        _state.value = PlaybackUiState(
            activeEntryId = entry.id,
            title = entry.contactName.ifBlank {
                entry.phoneNumberOrSource.ifBlank { localizedString(R.string.playback_err_unknown_title) }
            },
            subtitle = entry.phoneNumberOrSource.ifBlank { entry.appType },
            isPreparing = true,
            speed = _state.value.speed,
        )

        loadJob = scope.launch {
            // The dispatcher can discard a completed IO result on cancellation. Record
            // ownership before leaving IO and only transfer it once playback starts.
            val pending = PendingPlayback<MediaPlayer> { it.release() }
            var failure = R.string.playback_err_file_missing
            try {
                val player = withContext(Dispatchers.IO) {
                    val source = entry.getEffectiveFile()
                    check(source.isFile)
                    val audio = if (VaultEncryptionManager.isEncrypted(source)) {
                        checkNotNull(VaultEncryptionManager.decryptToTempPlaybackFile(appContext, source))
                            .also { pending.temporaryFile = it }
                    } else source
                    ensureActive()
                    failure = R.string.playback_err_unsupported
                    MediaPlayer().also { pending.player = it }.apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        setDataSource(audio.absolutePath)
                        prepare()
                    }
                }
                ensureActive()
                failure = R.string.playback_err_failed
                check(requestPlaybackFocus())
                player.setOnErrorListener { failed, what, extra ->
                    if (mediaPlayer === failed) {
                        AppLogger.w("MediaPlayer runtime error what=$what extra=$extra")
                        failPlayback()
                    }
                    true
                }
                player.setOnCompletionListener { completed ->
                    if (mediaPlayer === completed) {
                        val speed = _state.value.speed
                        releasePlayerInternal()
                        _state.value = PlaybackUiState(speed = speed)
                    }
                }
                val duration = player.duration.toLong().coerceAtLeast(1L)
                applySpeed(player, _state.value.speed)
                player.start()
                mediaPlayer = player
                currentTempFile = pending.temporaryFile
                pending.handoff()
                _state.value = _state.value.copy(
                    isPreparing = false,
                    isPlaying = true,
                    positionMs = 0L,
                    durationMs = duration,
                    errorMessage = null,
                )
                startProgressTicker()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive() // a superseded load must never close the replacement player
                AppLogger.e("Unable to load recording", error)
                failPlayback(failure)
            } finally {
                pending.close()
            }
        }
    }

    private fun failPlayback(message: Int = R.string.playback_err_failed) {
        releasePlayerInternal()
        _state.value = _state.value.copy(
            isPreparing = false,
            isPlaying = false,
            errorMessage = localizedString(message),
        )
    }

    fun pause() {
        val player = mediaPlayer ?: return
        runCatching {
            if (player.isPlaying) player.pause()
        }.onFailure {
            failPlayback()
            return
        }
        progressJob?.cancel()
        abandonPlaybackFocus()
        _state.value = _state.value.copy(
            isPlaying = false,
            positionMs = runCatching { player.currentPosition.toLong() }.getOrDefault(_state.value.positionMs),
        )
    }

    fun resume() {
        val player = mediaPlayer ?: return
        if (!requestPlaybackFocus()) {
            _state.value = _state.value.copy(
                isPlaying = false,
                errorMessage = localizedString(R.string.playback_err_failed),
            )
            return
        }
        runCatching {
            player.setVolume(1.0f, 1.0f)
            applySpeed(player, _state.value.speed)
            player.start()
        }.onFailure {
            failPlayback()
            return
        }
        _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
        startProgressTicker()
    }

    fun seekTo(positionMs: Long) {
        val player = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L)).toInt()
        runCatching { player.seekTo(clamped) }
        _state.value = _state.value.copy(positionMs = clamped.toLong())
    }

    fun cycleSpeed() {
        val next = when (_state.value.speed) {
            1.0f -> 1.5f
            1.5f -> 2.0f
            else -> 1.0f
        }
        _state.value = _state.value.copy(speed = next)
        val player = mediaPlayer ?: return
        if (_state.value.isPlaying) {
            applySpeed(player, next)
        }
    }

    fun stopAndClose() {
        releasePlayerInternal()
        _state.value = PlaybackUiState()
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer ?: break
                if (runCatching { player.isPlaying }.getOrDefault(false)) {
                    _state.value = _state.value.copy(
                        positionMs = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                    )
                }
                delay(250L)
            }
        }
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        runCatching {
            player.playbackParams = PlaybackParams().setSpeed(speed)
        }
    }

    private fun requestPlaybackFocus(): Boolean {
        val manager = audioManager ?: return true
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        lateinit var req: AudioFocusRequest
        req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attrs)
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener({ change ->
                if (audioFocusRequest === req) onFocusChanged(change)
            }, mainHandler)
            .build()
        val granted = runCatching {
            manager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }.getOrDefault(false)
        if (granted) audioFocusRequest = req
        return granted
    }

    private fun abandonPlaybackFocus() {
        val req = audioFocusRequest ?: return
        audioFocusRequest = null
        runCatching { audioManager?.abandonAudioFocusRequest(req) }
    }

    private fun releasePlayerInternal() {
        loadJob?.cancel()
        loadJob = null
        progressJob?.cancel()
        progressJob = null
        abandonPlaybackFocus()
        val player = mediaPlayer
        mediaPlayer = null
        player?.let {
            runCatching { if (player.isPlaying) player.stop() }
            runCatching { player.release() }
        }
        cleanupTempFile()
    }

    private fun cleanupTempFile() {
        currentTempFile?.let { file ->
            runCatching { file.delete() }
        }
        currentTempFile = null
    }

    private fun localizedString(resId: Int): String =
        ContextCompat.getContextForLanguage(appContext).getString(resId)

    companion object {
        @Volatile
        private var instance: PlaybackController? = null

        fun getInstance(context: Context): PlaybackController {
            return instance ?: synchronized(this) {
                instance ?: PlaybackController(context.applicationContext).also { instance = it }
            }
        }
    }
}
