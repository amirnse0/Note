package com.abbas.note.feature.note.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.AppLanguage
import com.abbas.note.core.model.settings.NoteLayout
import com.abbas.note.core.model.settings.PersianFont
import com.abbas.note.core.model.settings.ThemeMode
import com.abbas.note.core.model.settings.UserSettings
import com.abbas.note.feature.note.R
import com.abbas.note.feature.note.security.BiometricHelper
import com.abbas.note.feature.note.security.PasscodeConfirmDialog
import com.abbas.note.feature.note.security.PasscodeSetupDialog
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onThemeChange: (ThemeMode) -> Unit,
    onLatinFontChange: (AppFontFamily) -> Unit,
    onPersianFontChange: (PersianFont) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSharingChange: (Boolean) -> Unit,
    onShowDescriptionChange: (Boolean) -> Unit,
    onPreviewLinesChange: (Int) -> Unit,
    onNoteLayoutChange: (NoteLayout) -> Unit,
    onPasscodeSet: (String) -> Unit,
    onPasscodeCleared: () -> Unit,
    onBiometricUnlockChange: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    latinFontResolver: (AppFontFamily) -> FontFamily = { FontFamily.Default },
    persianFontResolver: (PersianFont) -> FontFamily = { FontFamily.Default },
) {
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showLayoutDialog by remember { mutableStateOf(false) }
    var showPasscodeSetup by remember { mutableStateOf(false) }
    var showPasscodeDisable by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val biometricHardwareAvailable = remember { BiometricHelper.isAvailable(context) }

    // Read the locale actually applied to the Activity rather than settings.language, which may be
    // SYSTEM. This is the same check the theme uses to pick a font family, so the two never disagree.
    val isPersianScript = LocalConfiguration.current.locales.get(0).language == "fa"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_up),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            SettingsSectionHeader(stringResource(R.string.settings_appearance))

            ListItem(
                leadingContent = { Icon(Icons.Outlined.Language, contentDescription = null) },
                headlineContent = { Text(stringResource(R.string.settings_language)) },
                supportingContent = { Text(stringResource(languageLabel(settings.language))) },
                modifier = Modifier.clickable { showLanguageDialog = true },
            )
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Palette, contentDescription = null) },
                headlineContent = { Text(stringResource(R.string.settings_theme)) },
                supportingContent = { Text(stringResource(themeLabel(settings.themeMode))) },
                modifier = Modifier.clickable { showThemeDialog = true },
            )
            // A single Font row that follows the language actually in effect. A Persian typeface
            // can't shape Latin text and vice versa, so only the relevant list is ever offered.
            // Both choices stay stored, so switching language restores the font picked for that
            // script rather than resetting it.
            ListItem(
                leadingContent = { Icon(Icons.Outlined.FormatSize, contentDescription = null) },
                headlineContent = { Text(stringResource(R.string.settings_font)) },
                supportingContent = {
                    Text(
                        text = if (isPersianScript) {
                            stringResource(persianFontLabel(settings.persianFont))
                        } else {
                            stringResource(fontLabel(settings.latinFont))
                        },
                        // Show the current pick in its own typeface — the fastest way to tell at a
                        // glance which font is active.
                        fontFamily = if (isPersianScript) {
                            persianFontResolver(settings.persianFont)
                        } else {
                            latinFontResolver(settings.latinFont)
                        },
                    )
                },
                modifier = Modifier.clickable { showFontDialog = true },
            )

            HorizontalDivider()
            SettingsSectionHeader(stringResource(R.string.settings_notes_section))

            // Same value the top-bar toggle writes to, so the two never drift apart.
            ListItem(
                leadingContent = {
                    Icon(
                        imageVector = if (settings.noteLayout.isGrid) {
                            Icons.Outlined.GridView
                        } else {
                            Icons.AutoMirrored.Outlined.ViewList
                        },
                        contentDescription = null,
                    )
                },
                headlineContent = { Text(stringResource(R.string.settings_note_layout)) },
                supportingContent = { Text(stringResource(layoutLabel(settings.noteLayout))) },
                modifier = Modifier.clickable { showLayoutDialog = true },
            )

            ListItem(
                leadingContent = { Icon(Icons.Filled.Share, contentDescription = null) },
                headlineContent = { Text(stringResource(R.string.settings_sharing)) },
                supportingContent = { Text(stringResource(R.string.settings_sharing_summary)) },
                trailingContent = {
                    Switch(
                        checked = settings.sharingEnabled,
                        onCheckedChange = onSharingChange,
                    )
                },
                modifier = Modifier.clickable { onSharingChange(!settings.sharingEnabled) },
            )
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Visibility, contentDescription = null) },
                headlineContent = { Text(stringResource(R.string.settings_show_description)) },
                supportingContent = { Text(stringResource(R.string.settings_show_description_summary)) },
                trailingContent = {
                    Switch(
                        checked = settings.showNoteDescription,
                        onCheckedChange = onShowDescriptionChange,
                    )
                },
                modifier = Modifier.clickable { onShowDescriptionChange(!settings.showNoteDescription) },
            )

            PreviewLinesSetting(
                // Locked in the list layout: row cards are a single line, so an adjustable value
                // there would be a control that visibly does nothing.
                enabled = settings.showNoteDescription && settings.noteLayout.isGrid,
                lines = settings.effectivePreviewLines,
                lockedToList = settings.noteLayout == NoteLayout.LIST,
                onLinesChange = onPreviewLinesChange,
            )

            HorizontalDivider()
            SettingsSectionHeader(stringResource(R.string.settings_security_section))

            ListItem(
                leadingContent = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                headlineContent = { Text(stringResource(R.string.settings_app_lock)) },
                supportingContent = { Text(stringResource(R.string.settings_app_lock_summary)) },
                trailingContent = {
                    Switch(
                        checked = settings.isAppLockActive,
                        onCheckedChange = { enable ->
                            if (enable) showPasscodeSetup = true else showPasscodeDisable = true
                        },
                    )
                },
                modifier = Modifier.clickable {
                    if (settings.isAppLockActive) showPasscodeDisable = true else showPasscodeSetup = true
                },
            )

            if (settings.isAppLockActive) {
                ListItem(
                    leadingContent = { Icon(Icons.Outlined.Password, contentDescription = null) },
                    headlineContent = { Text(stringResource(R.string.settings_change_passcode)) },
                    supportingContent = { Text(stringResource(R.string.settings_change_passcode_summary)) },
                    modifier = Modifier.clickable { showPasscodeSetup = true },
                )

                if (biometricHardwareAvailable) {
                    ListItem(
                        leadingContent = { Icon(Icons.Outlined.Fingerprint, contentDescription = null) },
                        headlineContent = { Text(stringResource(R.string.settings_biometric_unlock)) },
                        supportingContent = {
                            Text(stringResource(R.string.settings_biometric_unlock_summary))
                        },
                        trailingContent = {
                            Switch(
                                checked = settings.biometricUnlockEnabled,
                                onCheckedChange = onBiometricUnlockChange,
                            )
                        },
                        modifier = Modifier.clickable {
                            onBiometricUnlockChange(!settings.biometricUnlockEnabled)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.padding(8.dp))
        }
    }

    if (showPasscodeSetup) {
        PasscodeSetupDialog(
            // Only prove knowledge of the old passcode when there actually is one.
            requireCurrent = settings.hasPasscode,
            currentHash = settings.passcodeHash,
            currentSalt = settings.passcodeSalt,
            onPasscodeSet = { newPasscode ->
                onPasscodeSet(newPasscode)
                showPasscodeSetup = false
            },
            onDismiss = { showPasscodeSetup = false },
        )
    }

    if (showPasscodeDisable) {
        PasscodeConfirmDialog(
            title = stringResource(R.string.passcode_enter_to_disable),
            currentHash = settings.passcodeHash,
            currentSalt = settings.passcodeSalt,
            onVerified = {
                onPasscodeCleared()
                showPasscodeDisable = false
            },
            onDismiss = { showPasscodeDisable = false },
        )
    }

    if (showLanguageDialog) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = AppLanguage.entries,
            selected = settings.language,
            label = { stringResource(languageLabel(it)) },
            onSelected = {
                onLanguageChange(it)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showThemeDialog) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_theme),
            options = ThemeMode.entries,
            selected = settings.themeMode,
            label = { stringResource(themeLabel(it)) },
            onSelected = {
                onThemeChange(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showLayoutDialog) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_note_layout),
            options = NoteLayout.entries,
            selected = settings.noteLayout,
            label = { stringResource(layoutLabel(it)) },
            onSelected = {
                onNoteLayoutChange(it)
                showLayoutDialog = false
            },
            onDismiss = { showLayoutDialog = false },
        )
    }

    if (showFontDialog) {
        val fontDialogTitle = stringResource(R.string.settings_font)
        // The sample is script-specific: Latin pangram vs. Persian sentence, so the preview
        // actually exercises the glyphs the font will be used for.
        if (isPersianScript) {
            FontPickerDialog(
                title = fontDialogTitle,
                options = PersianFont.entries,
                selected = settings.persianFont,
                label = { stringResource(persianFontLabel(it)) },
                fontFor = persianFontResolver,
                sampleText = stringResource(R.string.font_sample_persian),
                onSelected = {
                    onPersianFontChange(it)
                    showFontDialog = false
                },
                onDismiss = { showFontDialog = false },
            )
        } else {
            FontPickerDialog(
                title = fontDialogTitle,
                options = AppFontFamily.entries,
                selected = settings.latinFont,
                label = { stringResource(fontLabel(it)) },
                fontFor = latinFontResolver,
                sampleText = stringResource(R.string.font_sample_latin),
                onSelected = {
                    onLatinFontChange(it)
                    showFontDialog = false
                },
                onDismiss = { showFontDialog = false },
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun PreviewLinesSetting(
    enabled: Boolean,
    lines: Int,
    onLinesChange: (Int) -> Unit,
    lockedToList: Boolean = false,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_preview_lines),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    },
                )
                Text(
                    // Say why it is locked rather than leaving a greyed-out control unexplained.
                    text = if (lockedToList) {
                        stringResource(R.string.settings_preview_lines_locked_list)
                    } else {
                        stringResource(R.string.settings_preview_lines_summary)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = lines.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            enabled = enabled,
            value = lines.toFloat(),
            onValueChange = { onLinesChange(it.roundToInt()) },
            valueRange = UserSettings.MIN_PREVIEW_LINES.toFloat()..UserSettings.MAX_PREVIEW_LINES.toFloat(),
            steps = UserSettings.MAX_PREVIEW_LINES - UserSettings.MIN_PREVIEW_LINES - 1,
        )
    }
}

@Composable
private fun <T> SettingsChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = option == selected,
                                onClick = { onSelected(option) },
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onSelected(option) },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label(option),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_close))
            }
        },
    )
}

/**
 * Font chooser that renders every option in its own typeface, plus a sample line, so the list can
 * be scanned visually instead of by name.
 *
 * Uses a lazy list because resolving ~17 downloadable families at once would otherwise kick off
 * every download on open; only the visible rows request their font.
 */
@Composable
private fun <T> FontPickerDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    fontFor: (T) -> FontFamily,
    sampleText: String,
    onSelected: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                items(options.size) { index ->
                    val option = options[index]
                    val fontFamily = fontFor(option)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = option == selected,
                                onClick = { onSelected(option) },
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onSelected(option) },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label(option),
                                style = MaterialTheme.typography.bodyLarge,
                                fontFamily = fontFamily,
                            )
                            Text(
                                text = sampleText,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = fontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_close))
            }
        },
    )
}

private fun layoutLabel(layout: NoteLayout): Int = when (layout) {
    NoteLayout.GRID -> R.string.layout_grid
    NoteLayout.LIST -> R.string.layout_list
}

private fun languageLabel(language: AppLanguage): Int = when (language) {
    AppLanguage.SYSTEM -> R.string.language_system
    AppLanguage.ENGLISH -> R.string.language_english
    AppLanguage.SPANISH -> R.string.language_spanish
    AppLanguage.ITALIAN -> R.string.language_italian
    AppLanguage.GERMAN -> R.string.language_german
    AppLanguage.PERSIAN -> R.string.language_persian
    AppLanguage.RUSSIAN -> R.string.language_russian
}

private fun themeLabel(themeMode: ThemeMode): Int = when (themeMode) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.EMERALD -> R.string.theme_emerald
    ThemeMode.OCEAN -> R.string.theme_ocean
    ThemeMode.SUNSET -> R.string.theme_sunset
    ThemeMode.ROSE -> R.string.theme_rose
    ThemeMode.VIOLET -> R.string.theme_violet
    ThemeMode.AMBER -> R.string.theme_amber
    ThemeMode.FOREST -> R.string.theme_forest
    ThemeMode.CRIMSON -> R.string.theme_crimson
    ThemeMode.SLATE -> R.string.theme_slate
}

private fun fontLabel(fontFamily: AppFontFamily): Int = when (fontFamily) {
    AppFontFamily.SYSTEM -> R.string.font_system
    AppFontFamily.SERIF -> R.string.font_serif
    AppFontFamily.SANS_SERIF -> R.string.font_sans_serif
    AppFontFamily.MONOSPACE -> R.string.font_monospace
    AppFontFamily.CURSIVE -> R.string.font_cursive
    AppFontFamily.ROBOTO -> R.string.font_roboto
    AppFontFamily.LORA -> R.string.font_lora
    AppFontFamily.MONTSERRAT -> R.string.font_montserrat
    AppFontFamily.OPEN_SANS -> R.string.font_open_sans
    AppFontFamily.NOTO_SERIF -> R.string.font_noto_serif
    AppFontFamily.PT_SANS -> R.string.font_pt_sans
    AppFontFamily.PT_SERIF -> R.string.font_pt_serif
    AppFontFamily.NUNITO -> R.string.font_nunito
    AppFontFamily.INTER -> R.string.font_inter
    AppFontFamily.RUBIK -> R.string.font_rubik
    AppFontFamily.MERRIWEATHER -> R.string.font_merriweather
    AppFontFamily.FIRA_SANS -> R.string.font_fira_sans
    AppFontFamily.JETBRAINS_MONO -> R.string.font_jetbrains_mono
    AppFontFamily.PLAYFAIR_DISPLAY -> R.string.font_playfair_display
}

private fun persianFontLabel(font: PersianFont): Int = when (font) {
    PersianFont.SYSTEM -> R.string.font_system
    PersianFont.VAZIRMATN -> R.string.font_vazirmatn
    PersianFont.NOTO_NASKH_ARABIC -> R.string.font_noto_naskh
    PersianFont.NOTO_SANS_ARABIC -> R.string.font_noto_sans_arabic
    PersianFont.MARKAZI_TEXT -> R.string.font_markazi
    PersianFont.AMIRI -> R.string.font_amiri
    PersianFont.SCHEHERAZADE_NEW -> R.string.font_scheherazade
    PersianFont.CAIRO -> R.string.font_cairo
    PersianFont.TAJAWAL -> R.string.font_tajawal
    PersianFont.ALMARAI -> R.string.font_almarai
    PersianFont.GULZAR -> R.string.font_gulzar
    PersianFont.NOTO_KUFI_ARABIC -> R.string.font_noto_kufi
    PersianFont.NOTO_NASTALIQ_URDU -> R.string.font_noto_nastaliq
    PersianFont.LALEZAR -> R.string.font_lalezar
    PersianFont.MIRZA -> R.string.font_mirza
    PersianFont.REEM_KUFI -> R.string.font_reem_kufi
    PersianFont.EL_MESSIRI -> R.string.font_el_messiri
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen(
            settings = UserSettings.DEFAULT,
            onThemeChange = {},
            onLatinFontChange = {},
            onPersianFontChange = {},
            onLanguageChange = {},
            onSharingChange = {},
            onShowDescriptionChange = {},
            onPreviewLinesChange = {},
            onNoteLayoutChange = {},
            onPasscodeSet = {},
            onPasscodeCleared = {},
            onBiometricUnlockChange = {},
            onBackClick = {},
        )
    }
}
