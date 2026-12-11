package io.avault.dialer.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.call.CallLogRepository
import io.avault.dialer.system.playback.PlaybackController
import io.avault.dialer.ui.common.AudioMiniPlayer
import io.avault.dialer.system.export.AudioExport
import io.avault.dialer.system.export.AudioExportFormat
import io.avault.dialer.system.export.AudioExporter
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.system.security.vaultAccessAllowed
import io.avault.dialer.system.storage.HierarchicalStorageManager
import io.avault.dialer.ui.screens.LockScreen
import io.avault.dialer.ui.theme.AVaultTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Private entry point for exports and post-call actions. The vault lock gates all reads. */
class ExportRecordingActivity : AppCompatActivity() {
    private var playingEntryId by mutableStateOf<String?>(null)
    private var busy by mutableStateOf(false)
    private var work: Job? = null
    private var pendingSave: AudioExport? = null
    private var awaitingDocument = false

    private fun accessAllowed() = vaultAccessAllowed(
        AppPreferences.getInstance(applicationContext).isAppLockEnabled(),
        AppLockManager.isUnlocked.value,
    )

    // The system picker and a long conversion can both outlive the unlocked session.
    // Recheck after ON_RESUME, when the foreground lock timeout has been evaluated.
    private suspend fun awaitExportAccess() {
        while (true) {
            if (lifecycle.withResumed {
                    if (isFinishing) throw CancellationException("Export closed")
                    accessAllowed()
                }) return
            AppLockManager.isUnlocked.first { it }
        }
    }

    private val saveDocument = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val audio = pendingSave
        pendingSave = null
        awaitingDocument = false
        val uri = if (result.resultCode == RESULT_OK) result.data?.data else null
        if (uri == null || audio == null) {
            audio?.file?.parentFile?.deleteRecursively()
            if (uri != null) lifecycleScope.launch(Dispatchers.IO) {
                runCatching { android.provider.DocumentsContract.deleteDocument(contentResolver, uri) }
            }
            busy = false
        } else {
            work = lifecycleScope.launch {
                try {
                    awaitExportAccess()
                    withContext(Dispatchers.IO) {
                        check(accessAllowed())
                        contentResolver.openOutputStream(uri, "wt")!!.use { output ->
                            audio.file.inputStream().use { input ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    currentCoroutineContext().ensureActive()
                                    check(AppLockManager.isUnlocked.value)
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    output.write(buffer, 0, count)
                                }
                            }
                        }
                    }
                    Toast.makeText(this@ExportRecordingActivity, R.string.export_saved, Toast.LENGTH_SHORT).show()
                    finish()
                } catch (error: Exception) {
                    // Remove partial user document rather than leave a misleading successful-looking file.
                    withContext(NonCancellable + Dispatchers.IO) {
                        runCatching { android.provider.DocumentsContract.deleteDocument(contentResolver, uri) }
                    }
                    if (error is CancellationException) throw error
                    showError()
                } finally {
                    audio.file.parentFile?.deleteRecursively()
                    busy = false
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        playingEntryId = savedInstanceState?.getString(STATE_PLAYING_ID)
        // Activity Result can return after process recreation while the system document picker is open.
        savedInstanceState?.getString(STATE_SAVE_PATH)?.let { path ->
            val file = File(path)
            val root = File(cacheDir, "shared_audio").canonicalPath + File.separator
            if (file.isFile && file.canonicalPath.startsWith(root)) {
                pendingSave = AudioExport(file, savedInstanceState.getString(STATE_SAVE_MIME) ?: "audio/*")
                awaitingDocument = true
                busy = true
            }
        }
        AppLockManager.init(this)
        val initialPrefs = AppPreferences.getInstance(applicationContext)
        updateRecentsPrivacyFlag(
            appLockEnabled = initialPrefs.isAppLockEnabled(),
            hideRecents = initialPrefs.isHideRecentsContentEnabled(),
        )
        setContent {
            val preferences = remember { AppPreferences.getInstance(applicationContext) }
            val themeSettings by preferences.themeSettingsFlow.collectAsStateWithLifecycle()
            val appLockEnabled by preferences.appLockEnabledFlow.collectAsStateWithLifecycle()
            val hideRecents by preferences.hideRecentsContentFlow.collectAsStateWithLifecycle()
            val unlocked by AppLockManager.isUnlocked.collectAsStateWithLifecycle()

            LaunchedEffect(appLockEnabled, hideRecents) {
                updateRecentsPrivacyFlag(appLockEnabled, hideRecents)
            }

            val dark = when (themeSettings.themeMode) {
                AppPreferences.ThemeMode.DARK -> true
                AppPreferences.ThemeMode.LIGHT -> false
                AppPreferences.ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            AVaultTheme(darkTheme = dark, dynamicColor = themeSettings.dynamicColorEnabled) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (appLockEnabled && !unlocked) {
                        LockScreen(onUnlocked = { AppLockManager.unlock() })
                    } else if (intent.action == ACTION_PLAY) {
                        NotificationPlayer()
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .safeDrawingPadding(),
                        ) {
                            var format by rememberSaveable { mutableStateOf(AudioExportFormat.ORIGINAL) }
                            AlertDialog(
                                onDismissRequest = { work?.cancel(); finish() },
                                modifier = Modifier.safeDrawingPadding(),
                                title = { Text(stringResource(R.string.export_title)) },
                                text = {
                                    Column(Modifier.verticalScroll(rememberScrollState())) {
                                        Text(stringResource(R.string.export_privacy_note), style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(12.dp))
                                        AudioExportFormat.entries.forEach { option ->
                                            Row(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 56.dp)
                                                    .selectable(selected = format == option, enabled = !busy, role = Role.RadioButton) { format = option },
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                RadioButton(selected = option == format, onClick = null, enabled = !busy)
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        stringResource(
                                                            when (option) {
                                                                AudioExportFormat.ORIGINAL -> R.string.export_original
                                                                AudioExportFormat.MP3 -> R.string.export_mp3
                                                                AudioExportFormat.WAV -> R.string.export_wav
                                                            }
                                                        )
                                                    )
                                                    Text(
                                                        stringResource(
                                                            when (option) {
                                                                AudioExportFormat.ORIGINAL -> R.string.export_original_description
                                                                AudioExportFormat.MP3 -> R.string.export_mp3_description
                                                                AudioExportFormat.WAV -> R.string.export_wav_description
                                                            }
                                                        ),
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                }
                                            }
                                        }
                                        FilledTonalButton(
                                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                                            enabled = !busy,
                                            onClick = { export(format, save = true) },
                                        ) { Text(stringResource(R.string.export_save_file)) }
                                        if (busy) {
                                            LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 12.dp))
                                            Text(stringResource(R.string.export_preparing), Modifier.padding(top = 8.dp))
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(enabled = !busy, onClick = { export(format, save = false) }) {
                                        Text(stringResource(R.string.general_share))
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { work?.cancel(); finish() }) {
                                        Text(stringResource(R.string.general_cancel))
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun resolveEntry(): CallLogEntry? {
        val repository = CallLogRepository.getInstance(this)
        val id = intent.getStringExtra(EXTRA_ENTRY_ID)
        if (id != null) return repository.getAll().firstOrNull { it.id == id }
        val uri = androidx.core.content.IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        return uri?.let(repository::findByUri)
    }

    @Composable
    private fun NotificationPlayer() {
        val controller = remember { PlaybackController.getInstance(applicationContext) }
        val playback by controller.state.collectAsStateWithLifecycle()
        var retryAttempt by remember { mutableStateOf(0) }
        LaunchedEffect(retryAttempt) {
            val retryId = playingEntryId
            if (retryId != null && retryAttempt == 0) return@LaunchedEffect
            val entry = withContext(Dispatchers.IO) { runCatching { resolveEntry() }.getOrNull() }
            lifecycle.withResumed {
                val locked = AppPreferences.getInstance(applicationContext).isAppLockEnabled() &&
                    !AppLockManager.isUnlocked.value
                if (locked || isFinishing) return@withResumed
                val current = controller.state.value
                if (retryId != null && (current.activeEntryId != retryId || current.errorMessage == null)) {
                    return@withResumed
                }
                if (entry == null || !entry.hasSavedAudio || (retryId != null && entry.id != retryId)) {
                    Toast.makeText(this@ExportRecordingActivity, R.string.playback_err_file_missing, Toast.LENGTH_LONG).show()
                    finish()
                    return@withResumed
                }
                if (current.activeEntryId != entry.id || (!current.isPlaying && !current.isPreparing)) {
                    controller.togglePlay(entry)
                }
                playingEntryId = entry.id
            }
        }
        LaunchedEffect(playingEntryId, playback.activeEntryId) {
            if (playingEntryId != null && playingEntryId != controller.state.value.activeEntryId) finish()
        }
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (playingEntryId == null) {
                LinearProgressIndicator()
            } else if (playback.activeEntryId == playingEntryId) {
                AudioMiniPlayer(
                    state = playback,
                    onTogglePlayPause = {
                        val current = controller.state.value
                        if (current.activeEntryId == playingEntryId && !current.isPreparing) {
                            when {
                                current.errorMessage != null -> retryAttempt++
                                current.isPlaying -> controller.pause()
                                else -> controller.resume()
                            }
                        }
                    },
                    onSeekTo = controller::seekTo,
                    onCycleSpeed = controller::cycleSpeed,
                    onClose = { finish() },
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            }
        }
    }

    private fun export(format: AudioExportFormat, save: Boolean) {
        if (busy || !accessAllowed()) return
        busy = true
        work = lifecycleScope.launch {
            var prepared: AudioExport? = null
            var handedOff = false
            try {
                val file = withContext(Dispatchers.IO) { resolveEntry()?.getEffectiveFile() }
                if (file == null) {
                    Toast.makeText(this@ExportRecordingActivity, R.string.playback_err_file_missing, Toast.LENGTH_LONG).show()
                    return@launch
                }
                awaitExportAccess()
                prepared = AudioExporter.prepare(applicationContext, file, format)
                awaitExportAccess()
                if (save) {
                    pendingSave = prepared
                    awaitingDocument = true
                    saveDocument.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = prepared.mimeType
                        putExtra(Intent.EXTRA_TITLE, prepared.file.name)
                    })
                } else {
                    val uri = HierarchicalStorageManager.getShareableUri(this@ExportRecordingActivity, prepared.file)
                    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = prepared.mimeType
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = ClipData.newRawUri("audio", uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }, getString(R.string.export_title)))
                    finish()
                }
                handedOff = true
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                pendingSave = null
                awaitingDocument = false
                showError()
            } finally {
                if (!handedOff) prepared?.file?.parentFile?.deleteRecursively()
                if (!save || !handedOff) busy = false
            }
        }
    }

    private fun showError() {
        Toast.makeText(this, R.string.export_failed, Toast.LENGTH_LONG).show()
    }

    override fun onResume() {
        super.onResume()
        val prefs = AppPreferences.getInstance(applicationContext)
        updateRecentsPrivacyFlag(
            appLockEnabled = prefs.isAppLockEnabled(),
            hideRecents = prefs.isHideRecentsContentEnabled(),
        )
        AppLockManager.onAppForegrounded(this)
    }

    override fun onPause() {
        super.onPause()
        AppLockManager.onAppBackgrounded()
    }

    override fun onStop() {
        super.onStop()
        if (playingEntryId != null && !isChangingConfigurations) {
            val controller = PlaybackController.getInstance(applicationContext)
            if (controller.state.value.activeEntryId == playingEntryId) controller.stopAndClose()
            if (!isFinishing) finish()
        }
    }

    private fun updateRecentsPrivacyFlag(appLockEnabled: Boolean, hideRecents: Boolean) {
        if (appLockEnabled && hideRecents) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_PLAYING_ID, playingEntryId)
        if (awaitingDocument) pendingSave?.let {
            outState.putString(STATE_SAVE_PATH, it.file.absolutePath)
            outState.putString(STATE_SAVE_MIME, it.mimeType)
        }
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        if (isFinishing && awaitingDocument) pendingSave?.file?.parentFile?.deleteRecursively()
        super.onDestroy()
    }

    companion object {
        private const val ACTION_PLAY = "io.avault.dialer.PLAY_RECORDING"
        private const val STATE_PLAYING_ID = "playing_entry_id"

        fun playIntent(context: Context, uri: Uri) = Intent(context, ExportRecordingActivity::class.java).apply {
            action = ACTION_PLAY
            putExtra(Intent.EXTRA_STREAM, uri)
            identifier = uri.toString()
            addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
        }

        private const val EXTRA_ENTRY_ID = "export_entry_id"
        private const val STATE_SAVE_PATH = "pending_save_path"
        private const val STATE_SAVE_MIME = "pending_save_mime"
        fun intent(context: Context, entryId: String) = Intent(context, ExportRecordingActivity::class.java).putExtra(EXTRA_ENTRY_ID, entryId)
    }
}
