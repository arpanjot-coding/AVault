/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.variant.LibrariesVariant
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryActionMode
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryBadges
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallLogRepository
import io.avault.dialer.data.call.RecordingCleanup
import io.avault.dialer.data.recording.CapturePlan
import io.avault.dialer.data.recording.RecordingCodec
import io.avault.dialer.data.recording.RecordingSource
import io.avault.dialer.review.hasPlayListing
import io.avault.dialer.review.openPlayListing
import io.avault.dialer.services.recording.backend.HelperAvailability
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.system.AppLanguageResolver
import io.avault.dialer.system.openAVaultHelperApp
import io.avault.dialer.system.openGithubWiki
import io.avault.dialer.system.openHumnodProduct
import io.avault.dialer.system.openHumnodPrivacy
import io.avault.dialer.system.openHumnodSupport
import io.avault.dialer.system.openHumnodTerms
import io.avault.dialer.system.permissions.PermissionChecks
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.system.security.VaultEncryptionManager
import io.avault.dialer.ui.common.ContactSelectionDialog
import io.avault.dialer.ui.common.M3DropdownField
import io.avault.dialer.ui.common.OptionItem
import io.avault.dialer.ui.common.ToggleListItem
import io.avault.dialer.ui.theme.AVaultBookmarkAmber
import io.avault.dialer.ui.theme.AVaultHumNodTealDark
import io.avault.dialer.ui.theme.AVaultHumNodTealLight
import io.avault.dialer.ui.theme.AVaultTheme
import io.avault.dialer.ui.theme.AVaultWhite
import io.avault.dialer.ui.viewmodels.ContactPickerState
import io.avault.dialer.ui.viewmodels.ContactPickerType
import io.avault.dialer.ui.viewmodels.ContactPickerViewModel
import io.avault.dialer.ui.viewmodels.SettingsActions
import io.avault.dialer.ui.viewmodels.SettingsViewModel
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onOpenSetupGuide: () -> Unit = {},
    initialOpenSponsor: Boolean = false,
    onSponsorConsumed: () -> Unit = {},
) {
    val updateTrigger by viewModel.updateTrigger.collectAsStateWithLifecycle()
    val contactPickerViewModel: ContactPickerViewModel = viewModel()
    val contactPickerState by contactPickerViewModel.contactPickerState.collectAsStateWithLifecycle()

    SettingsContent(
        preferences = viewModel.preferences,
        updateTrigger = updateTrigger,
        actions = viewModel,
        contactPickerState = contactPickerState,
        onOpenContactsIncoming = { contactPickerViewModel.openContactPicker(ContactPickerType.INCOMING) },
        onOpenContactsOutgoing = { contactPickerViewModel.openContactPicker(ContactPickerType.OUTGOING) },
        onConfirmContacts = { lookupIDs ->
            contactPickerViewModel.confirmContactPicker(lookupIDs)
            viewModel.refresh()
        },
        onDismissContacts = { contactPickerViewModel.dismissContactPicker() },
        modifier = modifier,
        onBack = onBack,
        onOpenSetupGuide = onOpenSetupGuide,
        initialOpenSponsor = initialOpenSponsor,
        onSponsorConsumed = onSponsorConsumed,
    )
}

@Composable
fun SettingsContent(
    preferences: AppPreferences,
    updateTrigger: Int,
    actions: SettingsActions,
    contactPickerState: ContactPickerState?,
    onOpenContactsIncoming: () -> Unit,
    onOpenContactsOutgoing: () -> Unit,
    onConfirmContacts: (Set<String>) -> Unit,
    onDismissContacts: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onOpenSetupGuide: () -> Unit = {},
    initialOpenSponsor: Boolean = false,
    onSponsorConsumed: () -> Unit = {},
) {
    var selectedCategory by rememberSaveable { mutableIntStateOf(0) }
    var showSponsorScreen by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val categories = listOf(
        R.string.settings_category_recording,
        R.string.settings_category_privacy,
        R.string.settings_category_storage,
        R.string.settings_category_appearance,
        R.string.settings_category_advanced,
        R.string.settings_section_about,
    )

    LaunchedEffect(initialOpenSponsor) {
        if (initialOpenSponsor) {
            showSponsorScreen = true
            onSponsorConsumed()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.a11y_back),
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Text(
                        text = stringResource(R.string.general_settings),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            letterSpacing = (-0.5).sp,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    item(key = "categories") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp),
                        ) {
                            categories.forEachIndexed { index, label ->
                                FilterChip(
                                    selected = selectedCategory == index,
                                    onClick = { selectedCategory = index },
                                    label = { Text(stringResource(label)) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                )
                            }
                        }
                    }
                    when (selectedCategory) {
                        0 -> {
                            item {
                                OutlinedButton(
                                    onClick = onOpenSetupGuide,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(R.string.settings_open_setup_guide))
                                }
                            }
                            item {
                                RecordingSection(
                                    preferences = preferences,
                                    updateTrigger = updateTrigger,
                                    actions = actions,
                                    onOpenContactsIncoming = onOpenContactsIncoming,
                                    onOpenContactsOutgoing = onOpenContactsOutgoing,
                                )
                            }
                        }

                        1 -> {
                            item {
                                SettingsSection(title = stringResource(R.string.dialer_channel_calls)) {
                                    SpamProtectionControls(preferences)
                                }
                            }
                            item { SecuritySection(preferences, updateTrigger, actions) }
                        }
                        2 -> item { StorageCleanupSection(preferences, updateTrigger, actions) }
                        3 -> item { VisualSection(preferences, updateTrigger, actions) }
                        4 -> {
                            item {
                                BridgeAndDialerSection(
                                    preferences = preferences,
                                    updateTrigger = updateTrigger,
                                    actions = actions,
                                    onOpenSetupGuide = onOpenSetupGuide,
                                )
                            }
                            item { AudioSection(preferences, updateTrigger, actions) }
                        }
                        5 -> item {
                            AboutSection(
                                versionString = actions.getAppVersion(),
                                onOpenSponsor = { showSponsorScreen = true },
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showSponsorScreen) {
        Dialog(
            onDismissRequest = { showSponsorScreen = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnClickOutside = false,
                dismissOnBackPress = true,
            ),
        ) {
            SponsorScreen(onDismiss = { showSponsorScreen = false })
        }
    }

    contactPickerState?.let { picker ->
        ContactSelectionDialog(
            title = when (picker.type) {
                ContactPickerType.INCOMING -> stringResource(R.string.settings_select_contacts_incoming)
                ContactPickerType.OUTGOING -> stringResource(R.string.settings_select_contacts_outgoing)
            },
            contacts = picker.contacts,
            initialSelection = picker.selectedContactsLookupId,
            onConfirm = onConfirmContacts,
            onDismiss = onDismissContacts,
        )
    }
}

@Composable
private fun AboutLink(
    label: String,
    icon: ImageVector,
    external: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Icon(
            imageVector = if (external) Icons.AutoMirrored.Rounded.OpenInNew
                else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun AboutSection(
    versionString: String,
    onOpenSponsor: () -> Unit,
) {
    val context = LocalContext.current
    var showLicensesDialog by remember { mutableStateOf(false) }
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val humnodTeal = if (isDarkSurface) AVaultHumNodTealDark else AVaultHumNodTealLight

    SettingsSection(title = stringResource(R.string.settings_section_about)) {
        ListItem(
            headlineContent = { Text(versionString) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
        AboutLink(stringResource(R.string.settings_open_github_Wiki), Icons.AutoMirrored.Rounded.MenuBook) {
            context.openGithubWiki()
        }
        AboutLink(stringResource(R.string.settings_support), Icons.Rounded.SupportAgent) {
            context.openHumnodSupport()
        }
        AboutLink(stringResource(R.string.settings_view_licenses), Icons.Rounded.Description, external = false) {
            showLicensesDialog = true
        }
        AboutLink(stringResource(R.string.settings_privacy_policy), Icons.Rounded.Shield) {
            context.openHumnodPrivacy()
        }
        AboutLink(stringResource(R.string.settings_terms_conditions), Icons.Rounded.Gavel) {
            context.openHumnodTerms()
        }
        if (context.hasPlayListing) {
            AboutLink(stringResource(R.string.review_settings), Icons.Rounded.Forum) {
                context.openPlayListing()
            }
        }
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
        FilledTonalButton(
            onClick = onOpenSponsor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .heightIn(min = 48.dp),
        ) {
            Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.sponsor_body_title),
                modifier = Modifier.weight(1f, fill = false),
                textAlign = TextAlign.Center,
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = humnodTeal.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, humnodTeal.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button) { context.openHumnodProduct() },
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AVaultWhite,
                    border = BorderStroke(1.dp, humnodTeal.copy(alpha = 0.20f)),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_humnod_logo),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_humnod_product_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = humnodTeal,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.settings_humnod_designed_by),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "www.humnod.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = humnodTeal,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }

    if (showLicensesDialog) {
        Dialog(
            onDismissRequest = { showLicensesDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(16.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.general_licenses),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(16.dp),
                    )
                    val libraries by produceLibraries(R.raw.aboutlibraries)
                    LibrariesContainer(
                        libraries,
                        Modifier
                            .fillMaxSize()
                            .weight(1f),
                        variant = LibrariesVariant.Refined,
                        badges = LibraryBadges(version = true, license = true, author = true, description = true, funding = false),
                        actionMode = LibraryActionMode.Chips,
                    )
                    TextButton(
                        onClick = { showLicensesDialog = false },
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(8.dp),
                    ) {
                        Text(stringResource(R.string.general_close))
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val currentThemeMode = remember(updateTrigger) { preferences.getThemeMode() }
    val isDynamicColorEnabled = remember(updateTrigger) { preferences.isDynamicColorEnabled() }
    val isShowToastsEnabled = remember(updateTrigger) { preferences.isShowToastsEnabled() }
    val isRecordingOverlayEnabled = remember(updateTrigger) { preferences.isOverlayEnabled() }
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val systemLanguageLabel = stringResource(R.string.settings_language_system)

    val resolvedAutoLanguage = remember(updateTrigger, configuration) {
        AppLanguageResolver.resolveCurrentDeviceLanguage()
    }
    val currentLanguage = remember(updateTrigger, configuration) {
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        if (currentLocales.isEmpty) {
            ""
        } else {
            val raw = currentLocales[0]?.toLanguageTag().orEmpty()
            AppLanguageResolver.matchTag(raw)?.bcp47Tag ?: ""
        }
    }

    val languageOptions = remember(resolvedAutoLanguage, systemLanguageLabel) {
        val autoLabel = "$systemLanguageLabel (${resolvedAutoLanguage.language.nativeDisplayName})"
        listOf(OptionItem("", autoLabel)) + AppLanguageResolver.SUPPORTED_LANGUAGES.map { lang ->
            OptionItem(lang.bcp47Tag, lang.nativeDisplayName)
        }
    }

    SettingsSection(title = stringResource(R.string.settings_section_visual)) {
        M3DropdownField(
            label = stringResource(R.string.settings_language),
            selected = languageOptions.find { it.key == currentLanguage } ?: languageOptions.first(),
            options = languageOptions,
            onOptionSelected = { actions.setAppLanguage(it.key) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )

        val themeOptions = AppPreferences.ThemeMode.entries.map { mode ->
            OptionItem(mode.key, stringResource(mode.displayNameResId))
        }
        val defaultThemeMode = AppPreferences.DefaultsValue.THEME_MODE.key
        M3DropdownField(
            label = stringResource(R.string.settings_theme_mode),
            selected = themeOptions.find { it.key == currentThemeMode.key }
                ?: themeOptions.find { it.key == defaultThemeMode }
                ?: themeOptions.first(),
            options = themeOptions,
            onOptionSelected = { actions.setThemeMode(AppPreferences.ThemeMode.fromKey(it.key)) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )

        ToggleListItem(
            label = stringResource(R.string.settings_dynamic_color),
            checked = isDynamicColorEnabled,
            onCheckedChange = { actions.setDynamicColorEnabled(it) },
        )
        ToggleListItem(
            label = stringResource(R.string.settings_show_toasts),
            checked = isShowToastsEnabled,
            onCheckedChange = { actions.setShowToastsEnabled(it) },
        )
        ToggleListItem(
            label = stringResource(R.string.settings_overlay_title),
            description = stringResource(R.string.settings_overlay_subtitle),
            checked = isRecordingOverlayEnabled,
            onCheckedChange = { enabled ->
                if (enabled && !PermissionChecks.hasOverlayPermission(context)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        "package:${context.packageName}".toUri(),
                    )
                    context.startActivity(intent)
                } else {
                    actions.setOverlayEnabled(enabled)
                }
            },
        )
    }
}

@Composable
private fun StorageCleanupSection(
    preferences: AppPreferences,
    updateTrigger: Int,
    actions: SettingsActions,
) {
    val isAutoDeleteEnabled = remember(updateTrigger) { preferences.isAutoDeleteEnabled() }
    val autoDeleteDays = remember(updateTrigger) { preferences.getAutoDeleteDays() }

    val retentionOptions = listOf(
        OptionItem("7", stringResource(R.string.retention_one_week)),
        OptionItem("14", stringResource(R.string.retention_two_weeks)),
        OptionItem("30", stringResource(R.string.retention_one_month)),
        OptionItem("60", stringResource(R.string.retention_two_months)),
        OptionItem("90", stringResource(R.string.retention_three_months)),
        OptionItem("180", stringResource(R.string.retention_six_months)),
        OptionItem("365", stringResource(R.string.retention_one_year)),
    )

    SettingsSection(title = stringResource(R.string.settings_storage_cleanup)) {
        ListItem(
            headlineContent = { Text(stringResource(R.string.settings_private_vault)) },
            supportingContent = { Text(stringResource(R.string.settings_private_vault_description)) },
            leadingContent = { Icon(Icons.Default.Lock, contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        ToggleListItem(
            label = stringResource(R.string.settings_auto_delete_conversations),
            checked = isAutoDeleteEnabled,
            onCheckedChange = { actions.setAutoDeleteEnabled(it) },
        )

        AnimatedVisibility(
            visible = isAutoDeleteEnabled,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                M3DropdownField(
                    label = stringResource(R.string.settings_retention_period),
                    selected = retentionOptions.find { it.key == autoDeleteDays.toString() } ?: retentionOptions[2],
                    options = retentionOptions,
                    onOptionSelected = {
                        val days = it.key.toIntOrNull() ?: 30
                        actions.setAutoDeleteDays(days)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = AVaultBookmarkAmber,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.settings_retention_tip),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                ManualCleanup(days = autoDeleteDays)
            }
        }
    }
}

@Composable
private fun ManualCleanup(days: Int) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { CallLogRepository.getInstance(context) }
    var preview by remember(days) { mutableStateOf<RecordingCleanup?>(null) }
    var busy by remember { mutableStateOf(false) }
    var result by rememberSaveable(days) { mutableStateOf<String?>(null) }

    fun runCleanup(confirmed: RecordingCleanup? = null) {
        if (busy) return
        busy = true
        preview = null
        result = null
        scope.launch {
            try {
                if (confirmed == null) {
                    val selection = withContext(Dispatchers.IO) { repository.previewCleanup(days) }
                    if (selection.count == 0) {
                        result = resources.getString(R.string.vault_none_eligible)
                    } else {
                        preview = selection
                    }
                } else {
                    val deleted = withContext(Dispatchers.IO) { repository.applyCleanup(confirmed) }
                    result = if (deleted == confirmed.count) {
                        resources.getString(R.string.settings_cleanup_result, deleted)
                    } else {
                        resources.getString(R.string.vault_cleanup_skipped, deleted, confirmed.count)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                result = resources.getString(R.string.recording_unexpected_error)
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
            onClick = { runCleanup() },
        ) {
            if (busy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(stringResource(R.string.vault_review_cleanup))
        }
        result?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }

    preview?.let { selection ->
        val cutoff = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(selection.cutoffMillis))
        AlertDialog(
            onDismissRequest = { preview = null },
            title = { Text(stringResource(R.string.vault_review_cleanup)) },
            text = {
                Text(
                    stringResource(R.string.vault_cleanup_cutoff, cutoff),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            },
            confirmButton = {
                TextButton(onClick = { runCleanup(confirmed = selection) }) {
                    Text(
                        pluralStringResource(R.plurals.vault_cleanup_confirm, selection.count, selection.count),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { preview = null }) { Text(stringResource(R.string.general_cancel)) }
            },
        )
    }
}

@Composable
private fun SecuritySection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val coroutineScope = rememberCoroutineScope()

    val isAppLockEnabled = remember(updateTrigger) { preferences.isAppLockEnabled() }
    val isBiometricEnabled = remember(updateTrigger) { preferences.isBiometricLockEnabled() }
    val autoLockTimeoutSeconds = remember(updateTrigger) { preferences.getAutoLockTimeoutSeconds() }
    val isEncryptionEnabled = remember(updateTrigger) { preferences.isEncryptionEnabled() }
    val isHideRecentsEnabled = remember(updateTrigger) { preferences.isHideRecentsContentEnabled() }
    var currentHasPin by remember(updateTrigger) { mutableStateOf(AppLockManager.hasPin(context)) }

    var showPinDialog by rememberSaveable { mutableStateOf(false) }
    var enableLockAfterPin by rememberSaveable { mutableStateOf(false) }
    var disableBiometricsAfterPin by rememberSaveable { mutableStateOf(false) }

    val timeoutOptions = listOf(
        OptionItem("0", stringResource(R.string.settings_auto_lock_immediate)),
        OptionItem("60", stringResource(R.string.settings_auto_lock_1m)),
        OptionItem("300", stringResource(R.string.settings_auto_lock_5m)),
    )

    SettingsSection(title = stringResource(R.string.settings_security_lock)) {
        ToggleListItem(
            label = stringResource(R.string.settings_app_lock),
            checked = isAppLockEnabled,
            onCheckedChange = { enabled ->
                val canUseBiometrics = isBiometricEnabled && AppLockManager.canAuthenticateBiometrics(context)
                if (enabled && !currentHasPin && !canUseBiometrics) {
                    enableLockAfterPin = true
                    showPinDialog = true
                } else {
                    actions.setAppLockEnabled(enabled)
                    if (enabled) AppLockManager.unlock()
                }
            },
            description = stringResource(R.string.settings_app_lock_description),
        )

        AnimatedVisibility(
            visible = isAppLockEnabled,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                ToggleListItem(
                    label = stringResource(R.string.settings_biometric_lock),
                    checked = isBiometricEnabled,
                    onCheckedChange = { enabled ->
                        if (!enabled && !currentHasPin) {
                            disableBiometricsAfterPin = true
                            showPinDialog = true
                        } else {
                            actions.setBiometricLockEnabled(enabled)
                        }
                    },
                    description = stringResource(R.string.settings_biometric_lock_description),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPinDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_app_pin),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = if (currentHasPin) stringResource(R.string.settings_app_pin_configured) else stringResource(R.string.settings_app_pin_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = if (currentHasPin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                M3DropdownField(
                    label = stringResource(R.string.settings_auto_lock_timeout_title),
                    selected = timeoutOptions.find { it.key == autoLockTimeoutSeconds.toString() }
                        ?: timeoutOptions.first(),
                    options = timeoutOptions,
                    onOptionSelected = { selected ->
                        actions.setAutoLockTimeoutSeconds(selected.key.toIntOrNull() ?: 0)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )

                ToggleListItem(
                    label = stringResource(R.string.settings_hide_recents),
                    checked = isHideRecentsEnabled,
                    onCheckedChange = { actions.setHideRecentsContentEnabled(it) },
                    description = stringResource(R.string.settings_hide_recents_description),
                )
            }
        }

        var encrypting by remember { mutableStateOf(false) }
        var encryptionResult by rememberSaveable { mutableStateOf<String?>(null) }
        ToggleListItem(
            label = stringResource(R.string.vault_encrypt_new),
            checked = isEncryptionEnabled,
            onCheckedChange = { actions.setEncryptionEnabled(it) },
            description = stringResource(R.string.vault_encrypt_scope),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !encrypting, role = Role.Button) {
                    if (encrypting) return@clickable
                    encrypting = true
                    encryptionResult = null
                    coroutineScope.launch {
                        try {
                            val count = withContext(Dispatchers.IO) {
                                VaultEncryptionManager.encryptExistingRecordings(context)
                            }
                            encryptionResult = resources.getString(R.string.settings_encrypt_result, count)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            encryptionResult = resources.getString(R.string.recording_unexpected_error)
                        } finally {
                            encrypting = false
                        }
                    }
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.vault_encrypt_previous),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (encrypting) stringResource(R.string.settings_encrypt_progress)
                        else encryptionResult ?: stringResource(R.string.settings_encrypt_existing_description),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showPinDialog) {
        // Never copy PIN digits into the activity's saved-state bundle.
        var pinInput by remember { mutableStateOf("") }
        var confirmPinInput by remember { mutableStateOf("") }
        var pinError by rememberSaveable { mutableStateOf("") }
        var isSavingPin by remember { mutableStateOf(false) }

        LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
            pinInput = ""
            confirmPinInput = ""
        }

        val dismissPinDialog = {
            if (!isSavingPin) {
                pinInput = ""
                confirmPinInput = ""
                pinError = ""
                showPinDialog = false
                enableLockAfterPin = false
                disableBiometricsAfterPin = false
            }
        }

        AlertDialog(
            onDismissRequest = dismissPinDialog,
            modifier = Modifier.safeDrawingPadding(),
            title = { Text(stringResource(R.string.pin_setup_title)) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.pin_setup_description),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { input ->
                            if (!isSavingPin && input.length <= 4 && input.all { it.isDigit() }) {
                                pinInput = input.map { it.digitToInt().digitToChar() }.joinToString("")
                            }
                        },
                        label = { Text(stringResource(R.string.pin_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = confirmPinInput,
                        onValueChange = { input ->
                            if (!isSavingPin && input.length <= 4 && input.all { it.isDigit() }) {
                                confirmPinInput = input.map { it.digitToInt().digitToChar() }.joinToString("")
                            }
                        },
                        label = { Text(stringResource(R.string.pin_confirm_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (pinError.isNotEmpty()) {
                        Text(pinError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSavingPin,
                    onClick = {
                        if (isSavingPin) return@TextButton
                        if (pinInput.length != 4) {
                            pinError = resources.getString(R.string.pin_error_length)
                        } else if (pinInput != confirmPinInput) {
                            pinError = resources.getString(R.string.pin_error_mismatch)
                        } else {
                            val pinToSave = pinInput
                            isSavingPin = true
                            coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                val saved = try {
                                    AppLockManager.setPinAsync(
                                        context, pinToSave,
                                        enableLock = enableLockAfterPin,
                                        disableBiometrics = disableBiometricsAfterPin,
                                    )
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (error: Exception) {
                                    pinError = resources.getString(R.string.biometric_authentication_error)
                                    false
                                }
                                if (!saved) {
                                    pinInput = ""
                                    confirmPinInput = ""
                                    isSavingPin = false
                                    return@launch
                                }
                                currentHasPin = true
                                if (enableLockAfterPin) {
                                    actions.setAppLockEnabled(true)
                                    AppLockManager.unlock()
                                }
                                if (disableBiometricsAfterPin) {
                                    actions.setBiometricLockEnabled(false)
                                }
                                Toast.makeText(context, resources.getString(R.string.pin_saved), Toast.LENGTH_SHORT).show()
                                pinInput = ""
                                confirmPinInput = ""
                                pinError = ""
                                enableLockAfterPin = false
                                disableBiometricsAfterPin = false
                                isSavingPin = false
                                showPinDialog = false
                            }
                        }
                    },
                ) {
                    Text(stringResource(R.string.general_save))
                }
            },
            dismissButton = {
                TextButton(enabled = !isSavingPin, onClick = dismissPinDialog) {
                    Text(stringResource(R.string.general_cancel))
                }
            },
        )
    }
}

@Composable
private fun RecordingSection(
    preferences: AppPreferences,
    updateTrigger: Int,
    actions: SettingsActions,
    onOpenContactsIncoming: () -> Unit,
    onOpenContactsOutgoing: () -> Unit,
) {
    val postRecordingFileNotifications = remember(updateTrigger) { preferences.isPostRecordingFileActionsNotificationEnabled() }
    val isVibrationEnabled = remember(updateTrigger) { preferences.isVibrationEnabled() }
    val manualRecordingStart = remember(updateTrigger) { preferences.isManualRecordingStartEnabled() }
    val recordThirdPartyCalls = remember(updateTrigger) { preferences.isRecordThirdPartyCallsEnabled() }
    val autoRecordIncoming = remember(updateTrigger) { preferences.isAutoRecordIncomingEnabled() }
    val autoRecordOutgoing = remember(updateTrigger) { preferences.isAutoRecordOutgoingEnabled() }
    val ignoreAnonymousIncoming = remember(updateTrigger) { preferences.isIgnoreAnonymousIncomingEnabled() }
    val ignoreCrossCountryIncoming = remember(updateTrigger) { preferences.isIgnoreCrossCountryIncomingEnabled() }
    val ignoreContactsModeIncoming = remember(updateTrigger) { preferences.getIgnoreContactsModeIncoming() }
    val ignoreContactsModeOutgoing = remember(updateTrigger) { preferences.getIgnoreContactsModeOutgoing() }
    val ignoreCrossCountryOutgoing = remember(updateTrigger) { preferences.isIgnoreCrossCountryOutgoingEnabled() }
    val ignoredContactsIncomingCount = remember(updateTrigger) { preferences.getIgnoredContactsIncoming().size }
    val ignoredContactsOutgoingCount = remember(updateTrigger) { preferences.getIgnoredContactsOutgoing().size }

    SettingsSection(title = stringResource(R.string.settings_section_recording)) {
        ToggleListItem(
            label = stringResource(R.string.settings_manual_recording_start),
            description = stringResource(R.string.settings_manual_recording_start_description),
            checked = manualRecordingStart,
            onCheckedChange = actions::setManualRecordingStart,
        )
        ToggleListItem(
            label = stringResource(R.string.settings_record_third_party_calls),
            description = stringResource(R.string.settings_record_third_party_calls_description),
            checked = recordThirdPartyCalls && !manualRecordingStart,
            enabled = !manualRecordingStart,
            onCheckedChange = actions::setRecordThirdPartyCalls,
        )
        ToggleListItem(
            label = stringResource(R.string.settings_auto_record_incoming),
            checked = autoRecordIncoming && !manualRecordingStart,
            onCheckedChange = { actions.setAutoRecordIncoming(it) },
            enabled = !manualRecordingStart,
        )
        AnimatedVisibility(
            visible = autoRecordIncoming && !manualRecordingStart,
            enter = fadeIn(animationSpec = tween(durationMillis = 400)) +
                expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                    expandFrom = Alignment.Top,
                ),
            exit = fadeOut(animationSpec = tween(durationMillis = 350)) +
                shrinkVertically(
                    animationSpec = tween(durationMillis = 350, easing = LinearOutSlowInEasing),
                    shrinkTowards = Alignment.Top,
                ),
        ) {
            Column {
                ToggleListItem(
                    label = stringResource(R.string.settings_ignore_anonymous_incoming),
                    checked = ignoreAnonymousIncoming,
                    onCheckedChange = { actions.setIgnoreAnonymousIncoming(it) },
                )
                ToggleListItem(
                    label = stringResource(R.string.settings_ignore_cross_country_incoming),
                    checked = ignoreCrossCountryIncoming,
                    onCheckedChange = { actions.setIgnoreCrossCountryIncoming(it) },
                    enabled = ignoreAnonymousIncoming,
                )
                IgnoreContactsOptions(
                    label = stringResource(R.string.settings_ignore_contacts_incoming),
                    selectedEnum = ignoreContactsModeIncoming,
                    selectedCount = ignoredContactsIncomingCount,
                    onSelected = { actions.setIgnoreContactsModeIncoming(it) },
                    onSelectContacts = onOpenContactsIncoming,
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

        ToggleListItem(
            label = stringResource(R.string.settings_auto_record_outgoing),
            checked = autoRecordOutgoing && !manualRecordingStart,
            onCheckedChange = { actions.setAutoRecordOutgoing(it) },
            enabled = !manualRecordingStart,
        )
        AnimatedVisibility(
            visible = autoRecordOutgoing && !manualRecordingStart,
            enter = fadeIn(animationSpec = tween(durationMillis = 400)) +
                expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                    expandFrom = Alignment.Top,
                ),
            exit = fadeOut(animationSpec = tween(durationMillis = 350)) +
                shrinkVertically(
                    animationSpec = tween(durationMillis = 350, easing = LinearOutSlowInEasing),
                    shrinkTowards = Alignment.Top,
                ),
        ) {
            Column {
                ToggleListItem(
                    label = stringResource(R.string.settings_ignore_cross_country_outgoing),
                    checked = ignoreCrossCountryOutgoing,
                    onCheckedChange = { actions.setIgnoreCrossCountryOutgoing(it) },
                )
                IgnoreContactsOptions(
                    label = stringResource(R.string.settings_ignore_contacts_outgoing),
                    selectedEnum = ignoreContactsModeOutgoing,
                    selectedCount = ignoredContactsOutgoingCount,
                    onSelected = { actions.setIgnoreContactsModeOutgoing(it) },
                    onSelectContacts = onOpenContactsOutgoing,
                )
            }
        }
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

        ToggleListItem(
            label = stringResource(R.string.settings_post_recording_notification),
            description = stringResource(R.string.settings_post_recording_notification_description),
            checked = postRecordingFileNotifications,
            onCheckedChange = { actions.setPostRecordingFileNotification(it) },
        )

        ToggleListItem(
            label = stringResource(R.string.settings_vibration_enabled),
            checked = isVibrationEnabled,
            onCheckedChange = { actions.setVibrationEnabled(it) },
        )
    }
}

@Composable
private fun BridgeAndDialerSection(
    preferences: AppPreferences,
    updateTrigger: Int,
    actions: SettingsActions,
    onOpenSetupGuide: () -> Unit,
) {
    val context = LocalContext.current
    val recordThirdPartyCalls = remember(updateTrigger) { preferences.isRecordThirdPartyCallsEnabled() }
    val preferHelperBridge = remember(updateTrigger) { preferences.isPreferHelperBridgeEnabled() }
    val dtmfTonesEnabled = remember(updateTrigger) { preferences.isDtmfTonesEnabled() }

    val helperBackend = remember(context) { HelperCaptureBackend.getInstance(context) }
    val helperState by helperBackend.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { helperBackend.refreshStatus() }

    val diagnosticText = helperState.diagnosticResId?.let { stringResource(it) }
        ?: helperState.diagnosticMessage

    SettingsSection(title = stringResource(R.string.settings_helper_section)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_helper_status_label),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = diagnosticText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (helperState.availability == HelperAvailability.INSTALLED_IDLE) {
                FilledTonalButton(
                    onClick = { context.openAVaultHelperApp() },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(stringResource(R.string.settings_open_helper))
                }
            }
        }

        OutlinedButton(
            onClick = onOpenSetupGuide,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Text(stringResource(R.string.settings_open_setup_guide))
        }

        ToggleListItem(
            label = stringResource(R.string.settings_prefer_helper),
            checked = preferHelperBridge,
            onCheckedChange = { actions.setPreferHelperBridgeEnabled(it) },
            description = stringResource(R.string.settings_prefer_helper_desc),
        )

        ToggleListItem(
            label = stringResource(R.string.settings_dtmf_tones),
            checked = dtmfTonesEnabled,
            onCheckedChange = { actions.setDtmfTonesEnabled(it) },
            description = stringResource(R.string.settings_dtmf_tones_desc),
        )

        if (recordThirdPartyCalls && helperState.status?.voipDetectionEnabled == false) {
            Text(
                text = stringResource(R.string.settings_helper_app_call_detection_off),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun AudioSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val audioSource = remember(updateTrigger) { preferences.getAudioSource() }
    val audioCodec = remember(updateTrigger) { preferences.getAudioCodec() }
    val isPlaybackCaptureAllowed = remember(updateTrigger) { preferences.isPlaybackCaptureAllowed() }
    val isAudioChannelSplitEnabled = remember(updateTrigger) { preferences.isAudioChannelSplitEnabled() }
    val savedBitRate = remember(updateTrigger) { preferences.getAudioBitRate() }

    SettingsSection(title = stringResource(R.string.settings_section_audio)) {
        val audioSourceOptions = RecordingSource.entries
            .filter { !it.isDebugOnly }
            .map { source ->
                OptionItem(
                    key = source.key,
                    label = stringResource(source.titleResId),
                    description = stringResource(source.descriptionResId),
                    enabled = Build.VERSION.SDK_INT >= source.minApi &&
                        (source.maxApi == null || Build.VERSION.SDK_INT <= source.maxApi),
                )
            }

        val selectedAudio = audioSourceOptions.find { it.key == audioSource.key }
            ?: audioSourceOptions.first()

        M3DropdownField(
            label = stringResource(R.string.settings_audio_source),
            selected = selectedAudio,
            options = audioSourceOptions,
            onOptionSelected = { actions.setAudioSource(it.key) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )

        val codecOptions = RecordingCodec.entries.map { codec ->
            val meetsStereoRequirement = !codec.isStereoOnly || isAudioChannelSplitEnabled
            OptionItem(
                key = codec.key,
                label = stringResource(codec.titleResId),
                enabled = codec.isSupported() && meetsStereoRequirement,
            )
        }

        M3DropdownField(
            label = stringResource(R.string.settings_audio_codec),
            selected = codecOptions.find { it.key == audioCodec.key && it.enabled }
                ?: codecOptions.first(),
            options = codecOptions,
            onOptionSelected = { actions.setAudioCodec(it.key) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )

        if (!LocalInspectionMode.current && audioCodec.key != RecordingCodec.AAC.key) {
            Text(
                text = stringResource(R.string.settings_audio_bitrate_recommendation),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }

        val minStereoBitRate = audioCodec.minStereoBitRate
        val bitrateOptions = listOf(6000, 8000, 10000, 12000, 16000, 32000, 64000, 128000)
            .map { kbps ->
                val isSupportedForCodec = audioCodec.isBitRateSupported(kbps)
                val isStereoSupported = if (isAudioChannelSplitEnabled && minStereoBitRate != null) kbps >= minStereoBitRate else true
                OptionItem(
                    key = kbps.toString(),
                    label = stringResource(R.string.audio_bitrate_kbps, kbps / 1000),
                    enabled = isSupportedForCodec && isStereoSupported,
                )
            }

        M3DropdownField(
            label = stringResource(R.string.settings_audio_bitrate),
            selected = bitrateOptions.find { it.key == savedBitRate.toString() && it.enabled }
                ?: bitrateOptions.first(),
            options = bitrateOptions,
            onOptionSelected = { actions.setAudioBitRate(it.key.toInt()) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )

        ToggleListItem(
            label = stringResource(R.string.settings_audio_channel_split),
            checked = isAudioChannelSplitEnabled,
            enabled = audioSource.isChannelSplitAllowed,
            onCheckedChange = { actions.setAudioChannelSplitEnabled(it) },
            description = stringResource(R.string.settings_audio_channel_split_desc),
        )

        ToggleListItem(
            label = stringResource(R.string.settings_audio_allow_playback_api),
            checked = isPlaybackCaptureAllowed,
            enabled = CapturePlan.AudioPlayback.isSupportedForAndroidVersion(),
            onCheckedChange = { actions.setPlaybackCaptureAllowed(it) },
            description = stringResource(R.string.settings_audio_allow_playback_api_desc),
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 6.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun IgnoreContactsOptions(
    label: String,
    selectedEnum: AppPreferences.IgnoreContactsMode,
    selectedCount: Int,
    onSelected: (AppPreferences.IgnoreContactsMode) -> Unit,
    onSelectContacts: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))

        AppPreferences.IgnoreContactsMode.entries.forEach { ignoreContactMode ->
            val isCurrentlySelected = selectedEnum == ignoreContactMode
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .selectable(
                        selected = isCurrentlySelected,
                        onClick = { onSelected(ignoreContactMode) },
                        role = Role.RadioButton,
                    )
                    .semantics(mergeDescendants = true) {}
                    .padding(vertical = 4.dp),
            ) {
                RadioButton(selected = isCurrentlySelected, onClick = null)
                Text(
                    text = when (ignoreContactMode) {
                        AppPreferences.IgnoreContactsMode.NONE -> stringResource(R.string.settings_ignore_contacts_none)
                        AppPreferences.IgnoreContactsMode.ALL -> stringResource(R.string.settings_ignore_contacts_all)
                        AppPreferences.IgnoreContactsMode.SELECTED -> stringResource(R.string.settings_ignore_contacts_selected)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
        AnimatedVisibility(
            visible = selectedEnum == AppPreferences.IgnoreContactsMode.SELECTED,
            enter = fadeIn(animationSpec = tween(400)) +
                expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                    expandFrom = Alignment.Top,
                ),
            exit = fadeOut(animationSpec = tween(300)) +
                shrinkVertically(
                    animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing),
                    shrinkTowards = Alignment.Top,
                ),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onSelectContacts,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(stringResource(R.string.settings_select_contacts, selectedCount))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    AVaultTheme(darkTheme = false, dynamicColor = false) {
        val mockContext = LocalContext.current
        val dummyPreferences = AppPreferences.getInstance(mockContext)
        val dummyActions = object : SettingsActions {
            override fun setManualRecordingStart(enabled: Boolean) {}
            override fun setAutoRecordIncoming(enabled: Boolean) {}
            override fun setAutoRecordOutgoing(enabled: Boolean) {}
            override fun setVibrationEnabled(enabled: Boolean) {}
            override fun setIgnoreAnonymousIncoming(enabled: Boolean) {}
            override fun setIgnoreCrossCountryIncoming(enabled: Boolean) {}
            override fun setIgnoreCrossCountryOutgoing(enabled: Boolean) {}
            override fun setIgnoreContactsModeIncoming(modeEnum: AppPreferences.IgnoreContactsMode) {}
            override fun setIgnoreContactsModeOutgoing(modeEnum: AppPreferences.IgnoreContactsMode) {}
            override fun setAudioSource(source: String) {}
            override fun setAudioCodec(codec: String) {}
            override fun setAudioBitRate(bitRate: Int) {}
            override fun setThemeMode(mode: AppPreferences.ThemeMode) {}
            override fun setDynamicColorEnabled(enabled: Boolean) {}
            override fun setShowToastsEnabled(enabled: Boolean) {}
            override fun setAppLanguage(languageCode: String) {}
            override fun getAppVersion(): String = "Version 2.2.0"
            override fun setPreferHelperBridgeEnabled(enabled: Boolean) {}
            override fun setDtmfTonesEnabled(enabled: Boolean) {}
            override fun setRecordThirdPartyCalls(enabled: Boolean) {}
            override fun setPostRecordingFileNotification(enabled: Boolean) {}
            override fun setOverlayEnabled(enabled: Boolean) {}
            override fun setPlaybackCaptureAllowed(enabled: Boolean) {}
            override fun setAudioChannelSplitEnabled(enabled: Boolean) {}
            override fun setAppLockEnabled(enabled: Boolean) {}
            override fun setBiometricLockEnabled(enabled: Boolean) {}
            override fun setAutoLockTimeoutSeconds(seconds: Int) {}
            override fun setEncryptionEnabled(enabled: Boolean) {}
            override fun setHideRecentsContentEnabled(enabled: Boolean) {}
            override fun setAutoDeleteEnabled(enabled: Boolean) {}
            override fun setAutoDeleteDays(days: Int) {}
        }

        SettingsContent(
            preferences = dummyPreferences,
            updateTrigger = 0,
            actions = dummyActions,
            contactPickerState = null,
            onOpenContactsIncoming = {},
            onOpenContactsOutgoing = {},
            onConfirmContacts = {},
            onDismissContacts = {},
        )
    }
}
