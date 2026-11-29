package com.kitsumed.shizucallrecorder.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.kitsumed.shizucallrecorder.R
import com.kitsumed.shizucallrecorder.data.AppPreferences
import com.kitsumed.shizucallrecorder.data.call.CallLogRepository
import com.kitsumed.shizucallrecorder.system.export.AudioExport
import com.kitsumed.shizucallrecorder.system.export.AudioExporter
import com.kitsumed.shizucallrecorder.system.export.AudioExportFormat
import com.kitsumed.shizucallrecorder.system.security.AppLockManager
import com.kitsumed.shizucallrecorder.system.storage.HierarchicalStorageManager
import com.kitsumed.shizucallrecorder.ui.screens.LockScreen
import com.kitsumed.shizucallrecorder.ui.theme.AVaultTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Private entry point shared by library and post-call exports. The vault lock gates all reads. */
class ExportRecordingActivity : AppCompatActivity() {
    private var busy by mutableStateOf(false)
    private var work: Job? = null
    private var pendingSave: AudioExport? = null
    private var awaitingDocument = false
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
                    withContext(Dispatchers.IO) {
                        contentResolver.openOutputStream(uri, "wt")!!.use { output ->
                            audio.file.inputStream().use { input ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    currentCoroutineContext().ensureActive()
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
        super.onCreate(savedInstanceState)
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
        val preferences = AppPreferences(this)
        if (preferences.isAppLockEnabled() && preferences.isHideRecentsContentEnabled()) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        setContent {
            val unlocked by AppLockManager.isUnlocked.collectAsState()
            val dark = when (preferences.getThemeMode()) {
                AppPreferences.ThemeMode.DARK -> true
                AppPreferences.ThemeMode.LIGHT -> false
                AppPreferences.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            AVaultTheme(darkTheme = dark, dynamicColor = preferences.isDynamicColorEnabled()) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (preferences.isAppLockEnabled() && !unlocked) {
                        LockScreen(onUnlocked = { AppLockManager.unlock() })
                    } else {
                        var format by remember { mutableStateOf(AudioExportFormat.ORIGINAL) }
                        AlertDialog(
                            onDismissRequest = { work?.cancel(); finish() },
                            title = { Text(stringResource(R.string.export_title)) },
                            text = {
                                Column(Modifier.verticalScroll(rememberScrollState())) {
                                    Text(stringResource(R.string.export_privacy_note), style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(12.dp))
                                    AudioExportFormat.entries.forEach { option ->
                                        Row(
                                            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                                .clickable(enabled = !busy) { format = option },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(selected = option == format, onClick = null, enabled = !busy)
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(stringResource(when (option) {
                                                    AudioExportFormat.ORIGINAL -> R.string.export_original
                                                    AudioExportFormat.MP3 -> R.string.export_mp3
                                                    AudioExportFormat.WAV -> R.string.export_wav
                                                }))
                                                Text(stringResource(when (option) {
                                                    AudioExportFormat.ORIGINAL -> R.string.export_original_description
                                                    AudioExportFormat.MP3 -> R.string.export_mp3_description
                                                    AudioExportFormat.WAV -> R.string.export_wav_description
                                                }), style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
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
                                Row {
                                    TextButton(onClick = { work?.cancel(); finish() }) { Text(stringResource(R.string.general_cancel)) }
                                    TextButton(enabled = !busy, onClick = { export(format, save = true) }) { Text(stringResource(R.string.export_save_file)) }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    private fun resolveFile(): File? {
        val repository = CallLogRepository.getInstance(this)
        val id = intent.getStringExtra(EXTRA_ENTRY_ID)
        val uri = androidx.core.content.IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        return repository.getAll().firstOrNull { entry ->
            if (id != null) entry.id == id
            else uri != null && runCatching { HierarchicalStorageManager.getShareableUri(this, entry.getEffectiveFile()) == uri }.getOrDefault(false)
        }?.getEffectiveFile()
    }

    private fun export(format: AudioExportFormat, save: Boolean) {
        if (busy || (AppPreferences(this).isAppLockEnabled() && !AppLockManager.isUnlocked.value)) return
        busy = true
        work = lifecycleScope.launch {
            var prepared: AudioExport? = null
            var handedOff = false
            try {
                val file = resolveFile() ?: error("Recording not found")
                prepared = AudioExporter.prepare(applicationContext, file, format)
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

    override fun onResume() { super.onResume(); AppLockManager.onAppForegrounded(this) }
    override fun onPause() { super.onPause(); AppLockManager.onAppBackgrounded() }

    override fun onSaveInstanceState(outState: Bundle) {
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
        private const val EXTRA_ENTRY_ID = "export_entry_id"
        private const val STATE_SAVE_PATH = "pending_save_path"
        private const val STATE_SAVE_MIME = "pending_save_mime"
        fun intent(context: Context, entryId: String) = Intent(context, ExportRecordingActivity::class.java).putExtra(EXTRA_ENTRY_ID, entryId)
    }
}
