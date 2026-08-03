package com.abbas.core.data.reopsitory

import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.NoteLayout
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

    /** Persists the notes layout. Written by the top-bar toggle as well as the Settings screen. */
    suspend fun setNoteLayout(layout: NoteLayout)

    /**
     * Hashes [passcode] with a freshly generated salt, stores it and turns the app lock on.
     * The raw passcode is never persisted.
     */
    suspend fun setPasscode(passcode: String)

    /** Removes the stored passcode and turns the app lock (and biometric unlock) off. */
    suspend fun clearPasscode()

    suspend fun setBiometricUnlockEnabled(enabled: Boolean)
}
