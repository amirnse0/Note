package com.abbas.core.data.reopsitory

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.AppLanguage
import com.abbas.note.core.model.settings.PersianFont
import com.abbas.note.core.model.settings.ThemeMode
import com.abbas.note.core.model.settings.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single DataStore instance for the whole app. Declared as a top-level [Context] extension so it
 * can also be read synchronously at startup (e.g. to apply the saved locale in `attachBaseContext`).
 */
val Context.userSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_settings"
)

/** Preference keys. Kept public so early-startup readers can reuse them. */
object SettingsKeys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LATIN_FONT = stringPreferencesKey("latin_font")
    val PERSIAN_FONT = stringPreferencesKey("persian_font")
    val LANGUAGE_TAG = stringPreferencesKey("language_tag")
    val SHARING_ENABLED = booleanPreferencesKey("sharing_enabled")
    val SHOW_NOTE_DESCRIPTION = booleanPreferencesKey("show_note_description")
    val NOTE_PREVIEW_LINES = intPreferencesKey("note_preview_lines")
}

@Singleton
class DefaultSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    private val dataStore = context.userSettingsDataStore

    override val userSettings: Flow<UserSettings> = dataStore.data.map { prefs ->
        prefs.toUserSettings()
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[SettingsKeys.THEME_MODE] = themeMode.name }
    }

    override suspend fun setLatinFont(font: AppFontFamily) {
        dataStore.edit { it[SettingsKeys.LATIN_FONT] = font.name }
    }

    override suspend fun setPersianFont(font: PersianFont) {
        dataStore.edit { it[SettingsKeys.PERSIAN_FONT] = font.name }
    }

    override suspend fun setLanguageTag(tag: String) {
        dataStore.edit { it[SettingsKeys.LANGUAGE_TAG] = tag }
    }

    override suspend fun setSharingEnabled(enabled: Boolean) {
        dataStore.edit { it[SettingsKeys.SHARING_ENABLED] = enabled }
    }

    override suspend fun setShowNoteDescription(show: Boolean) {
        dataStore.edit { it[SettingsKeys.SHOW_NOTE_DESCRIPTION] = show }
    }

    override suspend fun setNotePreviewLines(lines: Int) {
        val clamped = lines.coerceIn(
            UserSettings.MIN_PREVIEW_LINES,
            UserSettings.MAX_PREVIEW_LINES,
        )
        dataStore.edit { it[SettingsKeys.NOTE_PREVIEW_LINES] = clamped }
    }
}

/** Maps raw preferences into a [UserSettings], falling back to defaults for missing/invalid values. */
fun Preferences.toUserSettings(): UserSettings {
    val defaults = UserSettings.DEFAULT
    return UserSettings(
        themeMode = ThemeMode.fromName(this[SettingsKeys.THEME_MODE]),
        latinFont = AppFontFamily.fromName(this[SettingsKeys.LATIN_FONT]),
        persianFont = PersianFont.fromName(this[SettingsKeys.PERSIAN_FONT]),
        languageTag = this[SettingsKeys.LANGUAGE_TAG] ?: AppLanguage.DEFAULT.tag,
        sharingEnabled = this[SettingsKeys.SHARING_ENABLED] ?: defaults.sharingEnabled,
        showNoteDescription = this[SettingsKeys.SHOW_NOTE_DESCRIPTION] ?: defaults.showNoteDescription,
        notePreviewLines = (this[SettingsKeys.NOTE_PREVIEW_LINES] ?: defaults.notePreviewLines)
            .coerceIn(UserSettings.MIN_PREVIEW_LINES, UserSettings.MAX_PREVIEW_LINES),
    )
}
