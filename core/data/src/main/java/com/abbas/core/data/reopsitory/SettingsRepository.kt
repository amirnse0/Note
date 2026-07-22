package com.abbas.core.data.reopsitory

import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.PersianFont
import com.abbas.note.core.model.settings.ThemeMode
import com.abbas.note.core.model.settings.UserSettings
import kotlinx.coroutines.flow.Flow

/**
 * Persists and exposes the user's app settings.
 */
interface SettingsRepository {

    /** Stream of the current settings. Emits immediately with the persisted (or default) values. */
    val userSettings: Flow<UserSettings>

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setLatinFont(font: AppFontFamily)

    suspend fun setPersianFont(font: PersianFont)

    /** @param tag BCP-47 language tag, or "" to follow the system language. */
    suspend fun setLanguageTag(tag: String)

    suspend fun setSharingEnabled(enabled: Boolean)

    suspend fun setShowNoteDescription(show: Boolean)

    suspend fun setNotePreviewLines(lines: Int)
}
