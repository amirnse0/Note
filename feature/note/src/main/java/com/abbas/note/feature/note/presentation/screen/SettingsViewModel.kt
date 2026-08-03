package com.abbas.note.feature.note.presentation.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abbas.core.data.reopsitory.SettingsRepository
import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.NoteLayout
import com.abbas.note.core.model.settings.PersianFont
import com.abbas.note.core.model.settings.ThemeMode
import com.abbas.note.core.model.settings.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            // Seed synchronously with the persisted value so the first frame already reflects the
            // saved theme/font/language (avoids a flash of defaults and a spurious recreate).
            initialValue = runBlocking { settingsRepository.userSettings.first() },
        )

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(themeMode) }
    }

    fun setLatinFont(font: AppFontFamily) {
        viewModelScope.launch { settingsRepository.setLatinFont(font) }
    }

    fun setPersianFont(font: PersianFont) {
        viewModelScope.launch { settingsRepository.setPersianFont(font) }
    }

    fun setLanguageTag(tag: String) {
        viewModelScope.launch { settingsRepository.setLanguageTag(tag) }
    }

    fun setSharingEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSharingEnabled(enabled) }
    }

    fun setShowNoteDescription(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowNoteDescription(show) }
    }

    fun setNotePreviewLines(lines: Int) {
        viewModelScope.launch { settingsRepository.setNotePreviewLines(lines) }
    }

    fun setNoteLayout(layout: NoteLayout) {
        viewModelScope.launch { settingsRepository.setNoteLayout(layout) }
    }

    /** Stores a new passcode (hashed by the repository) and turns the app lock on. */
    fun setPasscode(passcode: String) {
        viewModelScope.launch { settingsRepository.setPasscode(passcode) }
    }

    /** Turns the app lock off and forgets the passcode. */
    fun clearPasscode() {
        viewModelScope.launch { settingsRepository.clearPasscode() }
    }

    fun setBiometricUnlockEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setBiometricUnlockEnabled(enabled) }
    }
}
