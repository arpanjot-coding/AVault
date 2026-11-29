/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.kitsumed.shizucallrecorder.ui.screens

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kitsumed.shizucallrecorder.R
import com.kitsumed.shizucallrecorder.ui.ExportRecordingActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import com.kitsumed.shizucallrecorder.data.call.CallLogEntry
import com.kitsumed.shizucallrecorder.data.call.CallLogRepository
import com.kitsumed.shizucallrecorder.integrations.shizuku.ShizukuConnectionManager
import com.kitsumed.shizucallrecorder.system.openShizukuManager
import com.kitsumed.shizucallrecorder.system.storage.HierarchicalStorageManager
import com.kitsumed.shizucallrecorder.utils.AppLogger
import com.kitsumed.shizucallrecorder.ui.theme.*
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallsDashboardScreen(
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val appPreferences = remember { com.kitsumed.shizucallrecorder.data.AppPreferences(context) }
    var isAutoDeleteEnabled by remember { mutableStateOf(appPreferences.isAutoDeleteEnabled()) }

    val repository = remember { CallLogRepository.getInstance(context) }
    val allCalls by repository.entriesFlow.collectAsState()

    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == com.kitsumed.shizucallrecorder.data.AppPreferences.Key.AUTO_DELETE_ENABLED.id) {
                isAutoDeleteEnabled = appPreferences.isAutoDeleteEnabled()
            }
        }
        appPreferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            appPreferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    var deleteTargetEntry by remember { mutableStateOf<CallLogEntry?>(null) }
    var deleting by remember { mutableStateOf(false) }
    var bookmarkMutations by remember { mutableStateOf(setOf<String>()) }
    var currentlyPlayingEntry by remember { mutableStateOf<CallLogEntry?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableIntStateOf(0) }
    var totalDurationMs by remember { mutableIntStateOf(0) }

    val mediaPlayer = remember { MediaPlayer() }
    val playbackScope = rememberCoroutineScope()
    var playbackJob by remember { mutableStateOf<Job?>(null) }
    var playbackGeneration by remember { mutableIntStateOf(0) }
    var isPreparing by remember { mutableStateOf(false) }
    var playbackTempFile by remember { mutableStateOf<File?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            playbackGeneration++
            playbackJob?.cancel()
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {}
            com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.clearTempPlayback(context)
        }
    }

    // Playback tracking loop
    LaunchedEffect(currentlyPlayingEntry, isPlaying) {
        while (isPlaying && currentlyPlayingEntry != null) {
            try {
                currentPositionMs = mediaPlayer.currentPosition
                totalDurationMs = mediaPlayer.duration.coerceAtLeast(1)
            } catch (_: Exception) {}
            delay(250)
        }
    }

    fun playAudio(entry: CallLogEntry) {
        try {
            if (currentlyPlayingEntry?.id == entry.id && !isPreparing) {
                if (isPlaying) mediaPlayer.pause() else mediaPlayer.start()
                isPlaying = !isPlaying
                return
            }
            playbackJob?.cancel()
            val generation = ++playbackGeneration
            mediaPlayer.reset()
            playbackTempFile?.delete()
            playbackTempFile = null
            currentlyPlayingEntry = null
            isPlaying = false
            isPreparing = true
            playbackJob = playbackScope.launch {
                var ownedPlayback: File? = null
                try {
                    val file = entry.getEffectiveFile()
                    val playbackFile = withContext(Dispatchers.IO) {
                        check(file.isFile) { "Recording is missing" }
                        val decrypted = if (com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.isEncrypted(file) || file.extension == com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.VAULT_EXTENSION) {
                            com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.decryptToTempPlaybackFile(context, file) ?: error("Recording decryption failed")
                        } else file
                        if (decrypted != file) ownedPlayback = decrypted
                        try {
                            kotlinx.coroutines.currentCoroutineContext().ensureActive()
                            decrypted
                        } catch (error: Throwable) {
                            if (decrypted != file) decrypted.delete()
                            throw error
                        }
                    }
                    if (generation != playbackGeneration) {
                        if (playbackFile != file) playbackFile.delete()
                        return@launch
                    }
                    if (playbackFile != file) playbackTempFile = playbackFile
                    ownedPlayback = null
                    mediaPlayer.setOnPreparedListener {
                        if (generation == playbackGeneration) {
                            isPreparing = false
                            currentlyPlayingEntry = entry
                            totalDurationMs = it.duration
                            it.start()
                            isPlaying = true
                        }
                    }
                    mediaPlayer.setOnCompletionListener {
                        if (generation == playbackGeneration) {
                            it.reset()
                            isPlaying = false
                            currentlyPlayingEntry = null
                            currentPositionMs = 0
                            playbackTempFile?.delete()
                            playbackTempFile = null
                        }
                    }
                    mediaPlayer.setOnErrorListener { _, _, _ ->
                        if (generation == playbackGeneration) {
                            isPreparing = false
                            isPlaying = false
                            currentlyPlayingEntry = null
                            playbackTempFile?.delete()
                            playbackTempFile = null
                            Toast.makeText(context, R.string.dashboard_play_failed, Toast.LENGTH_SHORT).show()
                        }
                        true
                    }
                    mediaPlayer.setDataSource(playbackFile.absolutePath)
                    mediaPlayer.prepareAsync()
                } catch (error: Exception) {
                    // Cancellation can discard withContext's completed result before the Main handoff.
                    ownedPlayback?.delete()
                    if (error is CancellationException) throw error
                    if (generation == playbackGeneration) {
                        isPreparing = false
                        playbackTempFile?.delete()
                        playbackTempFile = null
                        AppLogger.e("Failed to play recording", error)
                        Toast.makeText(context, R.string.dashboard_play_failed, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } catch (error: Exception) {
            isPreparing = false
            Toast.makeText(context, R.string.dashboard_play_failed, Toast.LENGTH_SHORT).show()
        }
    }

    fun stopAudio() {
        playbackGeneration++
        playbackJob?.cancel()
        isPreparing = false
        try {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.stop()
            }
            mediaPlayer.reset()
        } catch (_: Exception) {}
        com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.clearTempPlayback(context)
        currentlyPlayingEntry = null
        isPlaying = false
        currentPositionMs = 0
        totalDurationMs = 0
    }

    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_PAUSE) {
        stopAudio()
    }

    fun shareAudio(entry: CallLogEntry) {
        stopAudio()
        context.startActivity(ExportRecordingActivity.intent(context, entry.id))
    }

    // Counts for filter chips
    val savedCount = remember(allCalls) { allCalls.count { it.isBookmarked } }
    val phoneCount = remember(allCalls) { allCalls.count { it.appType.equals("Cellular", true) || it.appType.equals("Phone", true) } }
    val whatsAppCount = remember(allCalls) { allCalls.count { it.appType.contains("WhatsApp", true) } }
    val telegramCount = remember(allCalls) { allCalls.count { it.appType.contains("Telegram", true) } }
    val otherCount = remember(allCalls) { allCalls.size - phoneCount - whatsAppCount - telegramCount }

    // Filtered list
    val filteredCalls = remember(allCalls, selectedFilter, searchQuery) {
        allCalls.filter { entry ->
            val matchesFilter = when (selectedFilter) {
                "Saved" -> entry.isBookmarked
                "Phone" -> entry.appType.equals("Cellular", true) || entry.appType.equals("Phone", true)
                "WhatsApp" -> entry.appType.contains("WhatsApp", true)
                "Telegram" -> entry.appType.contains("Telegram", true)
                "VoIP" -> !entry.appType.equals("Cellular", true)
                else -> true
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                entry.contactName.contains(searchQuery, ignoreCase = true) ||
                        entry.phoneNumberOrSource.contains(searchQuery, ignoreCase = true) ||
                        entry.appType.contains(searchQuery, ignoreCase = true)
            }
            matchesFilter && matchesSearch
        }
    }

    // Group calls by date
    val dateLocaleTags = resources.configuration.locales.toLanguageTags()
    val groupedCalls = remember(filteredCalls, dateLocaleTags) {
        filteredCalls.groupBy { it.getDateGroup(context) }
    }

    var isShizukuReady by remember { mutableStateOf(false) }
    fun refreshConnection() {
        isShizukuReady = ShizukuConnectionManager.isAvailable() &&
            ShizukuConnectionManager.hasPermission(context)
    }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        refreshConnection()
    }
    DisposableEffect(Unit) {
        val received = rikka.shizuku.Shizuku.OnBinderReceivedListener { refreshConnection() }
        val dead = rikka.shizuku.Shizuku.OnBinderDeadListener { isShizukuReady = false }
        val permission = rikka.shizuku.Shizuku.OnRequestPermissionResultListener { _, _ -> refreshConnection() }
        rikka.shizuku.Shizuku.addBinderReceivedListenerSticky(received)
        rikka.shizuku.Shizuku.addBinderDeadListener(dead)
        rikka.shizuku.Shizuku.addRequestPermissionResultListener(permission)
        onDispose {
            rikka.shizuku.Shizuku.removeBinderReceivedListener(received)
            rikka.shizuku.Shizuku.removeBinderDeadListener(dead)
            rikka.shizuku.Shizuku.removeRequestPermissionResultListener(permission)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(com.kitsumed.shizucallrecorder.R.drawable.ic_app_logo),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp).clip(CircleShape)
                        )
                        Text("AVault", style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = { isSearchActive = !isSearchActive }) {
                            Icon(
                                imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = resources.getString(R.string.dashboard_search),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        if (appPreferences.isAppLockEnabled()) {
                            IconButton(onClick = { com.kitsumed.shizucallrecorder.system.security.AppLockManager.lock() }) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = resources.getString(R.string.dashboard_lock),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = resources.getString(R.string.general_settings),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Expandable Search Bar
                AnimatedVisibility(
                    visible = isSearchActive,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(resources.getString(R.string.dashboard_search_hint), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = resources.getString(R.string.dashboard_clear), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )
                }
            }
        },
        bottomBar = {
            // Audio Player Strip when playing
            AnimatedVisibility(
                visible = currentlyPlayingEntry != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                currentlyPlayingEntry?.let { entry ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 6.dp,
                        shadowElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.contactName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.appType} • ${formatMs(currentPositionMs)} / ${formatMs(totalDurationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilledTonalIconButton(onClick = { playAudio(entry) }) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isPlaying) resources.getString(R.string.general_pause) else resources.getString(R.string.general_play)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(onClick = { stopAudio() }) {
                                        Icon(Icons.Default.Close, contentDescription = resources.getString(R.string.dashboard_close_player))
                                    }
                                }
                            }

                            if (totalDurationMs > 0) {
                                Slider(
                                    value = currentPositionMs.toFloat(),
                                    onValueChange = { newPos ->
                                        currentPositionMs = newPos.toInt()
                                        try {
                                            mediaPlayer.seekTo(newPos.toInt())
                                        } catch (_: Exception) {}
                                    },
                                    valueRange = 0f..totalDurationMs.toFloat(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp, top = 4.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 12.dp)) {
                        Text(resources.getString(R.string.dashboard_headline),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            onClick = { if (!isShizukuReady) context.openShizukuManager() },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isShizukuReady) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(if (isShizukuReady) Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(if (isShizukuReady) resources.getString(R.string.dashboard_ready) else resources.getString(R.string.dashboard_connect),
                                        style = MaterialTheme.typography.titleSmall)
                                    Text(if (isShizukuReady) resources.getString(R.string.dashboard_recording_settings)
                                        else resources.getString(R.string.dashboard_connect_description),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (!isShizukuReady) Icon(Icons.Default.ChevronRight, resources.getString(R.string.dashboard_open_shizuku))
                            }
                        }
                    }
                }
                // Compact Key Metrics Strip (Sleek, minimal, non-intrusive)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = resources.getString(R.string.dashboard_library),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = resources.getString(R.string.dashboard_recordings_count, allCalls.size),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = resources.getString(R.string.dashboard_auto_delete),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isAutoDeleteEnabled) resources.getString(R.string.dashboard_delete_after, appPreferences.getAutoDeleteDays()) else resources.getString(R.string.dashboard_keep),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()) {
                        val filters = listOf("All" to allCalls.size, "Saved" to savedCount,
                            "Phone" to phoneCount, "WhatsApp" to whatsAppCount)
                        items(filters) { (name, count) ->
                            FilterChip(selected = selectedFilter == name,
                                onClick = { selectedFilter = name },
                                label = { Text(resources.getString(R.string.dashboard_filter_count, when (name) { "All" -> resources.getString(R.string.dashboard_all); "Saved" -> resources.getString(R.string.dashboard_saved); "Phone" -> resources.getString(R.string.dashboard_phone); else -> name }, count)) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer))
                        }
                    }
                }

                // 5. Calls List or Empty Placeholder
                if (filteredCalls.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    modifier = Modifier.size(54.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = if (searchQuery.isNotEmpty()) resources.getString(R.string.dashboard_empty_search) else if (selectedFilter != "All") resources.getString(R.string.dashboard_empty_filter) else resources.getString(R.string.dashboard_empty_title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (searchQuery.isNotEmpty())
                                        resources.getString(R.string.dashboard_empty_search_hint)
                                    else if (selectedFilter != "All")
                                        resources.getString(R.string.dashboard_empty_filter_hint)
                                    else
                                        resources.getString(R.string.dashboard_empty_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    groupedCalls.forEach { (dateGroup, callsInGroup) ->
                        item {
                            Text(
                                text = dateGroup,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp, start = 4.dp)
                            )
                        }

                        items(callsInGroup) { entry ->
                            CallLogRow(
                                entry = entry,
                                isPlaying = currentlyPlayingEntry?.id == entry.id && isPlaying,
                                showBookmark = true,
                                onPlay = { playAudio(entry) },
                                onShare = { shareAudio(entry) },
                                onDelete = { deleteTargetEntry = entry },
                                onToggleBookmark = {
                                    if (entry.id !in bookmarkMutations) {
                                        bookmarkMutations = bookmarkMutations + entry.id
                                        playbackScope.launch {
                                            try {
                                                val isNowSaved = withContext(Dispatchers.IO) { repository.toggleBookmark(entry.id) }
                                                Toast.makeText(context, if (isNowSaved) R.string.dashboard_bookmark_added else R.string.dashboard_bookmark_removed, Toast.LENGTH_SHORT).show()
                                            } catch (error: Exception) {
                                                if (error is CancellationException) throw error
                                                AppLogger.e("Failed to update bookmark", error)
                                                Toast.makeText(context, R.string.recording_unexpected_error, Toast.LENGTH_LONG).show()
                                            } finally {
                                                bookmarkMutations = bookmarkMutations - entry.id
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    deleteTargetEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { if (!deleting) deleteTargetEntry = null },
            title = { Text(resources.getString(R.string.dashboard_delete_title)) },
            text = { Text(resources.getString(R.string.dashboard_delete_message, entry.contactName)) },
            confirmButton = {
                TextButton(
                    enabled = !deleting,
                    onClick = {
                        stopAudio()
                        deleting = true
                        playbackScope.launch {
                            try {
                                val deleted = withContext(Dispatchers.IO) { repository.delete(entry.id) }
                                if (deleted) {
                                    deleteTargetEntry = null
                                    Toast.makeText(context, R.string.dashboard_entry_deleted, Toast.LENGTH_SHORT).show()
                                } else Toast.makeText(context, R.string.delete_recording_confirmation_failed, Toast.LENGTH_LONG).show()
                            } catch (error: Exception) {
                                if (error is CancellationException) throw error
                                AppLogger.e("Failed to delete recording", error)
                                Toast.makeText(context, R.string.delete_recording_confirmation_failed, Toast.LENGTH_LONG).show()
                            } finally { deleting = false }
                        }
                    }
                ) {
                    Text(resources.getString(R.string.general_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(enabled = !deleting, onClick = { deleteTargetEntry = null }) {
                    Text(resources.getString(R.string.general_cancel))
                }
            }
        )
    }
}

@Composable
private fun CallLogRow(
    entry: CallLogEntry,
    isPlaying: Boolean,
    showBookmark: Boolean,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    var isMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isPlaying) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onPlay() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Initial with Lavender Theme
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.getAvatarInitial(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Contact Info Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.contactName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (entry.isBookmarked) {
                    Text(resources.getString(R.string.dashboard_bookmarked), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val appLabel = when {
                        entry.appType.contains("WhatsApp", true) -> "WhatsApp"
                        entry.appType.contains("Telegram", true) -> "Telegram"
                        else -> if (entry.appType.equals("Cellular", true) || entry.appType.equals("Phone", true)) resources.getString(R.string.dashboard_cellular) else entry.appType
                    }
                    val darkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f
                    val appColor = when {
                        entry.appType.contains("WhatsApp", true) -> if (darkSurface) Color(0xFF83D5A3) else Color(0xFF14743F)
                        entry.appType.contains("Telegram", true) -> if (darkSurface) Color(0xFF9CCDF0) else Color(0xFF006BA0)
                        else -> MaterialTheme.colorScheme.secondary
                    }
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = appColor, fontWeight = FontWeight.SemiBold)) {
                                append(if (entry.isIncoming()) "↙ $appLabel" else "↗ $appLabel")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                append(" • ")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                append(entry.getFormattedTime())
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                append(" • ")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                append(entry.getFormattedDuration())
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // High-Contrast Circular Play Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(1.dp, if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) resources.getString(R.string.general_pause) else resources.getString(R.string.general_play),
                    tint = if (isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Options Overflow Menu
            Box {
                IconButton(
                    onClick = { isMenuExpanded = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = resources.getString(R.string.dashboard_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(resources.getString(R.string.dashboard_export)) },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        onClick = {
                            isMenuExpanded = false
                            onShare()
                        }
                    )
                    if (showBookmark) {
                        DropdownMenuItem(
                            text = { Text(if (entry.isBookmarked) resources.getString(R.string.dashboard_remove_bookmark) else resources.getString(R.string.dashboard_add_bookmark)) },
                            leadingIcon = { Icon(if (entry.isBookmarked) Icons.Default.BookmarkRemove else Icons.Default.BookmarkAdd, contentDescription = null) },
                            onClick = {
                                isMenuExpanded = false
                                onToggleBookmark()
                            }
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(resources.getString(R.string.dashboard_delete_permanently), color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        onClick = {
                            isMenuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
