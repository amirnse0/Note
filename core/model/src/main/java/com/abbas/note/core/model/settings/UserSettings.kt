package com.abbas.note.core.model.settings

/**
 * All user-configurable preferences, persisted by the settings repository.
 *
 * @param themeMode visual theme (system / light / dark / a named color theme).
 * @param latinFont typography font used for Latin (non-Persian) languages.
 * @param persianFont typography font used when the app language is Persian.
 * @param languageTag BCP-47 tag of the selected language ("" = follow system).
 * @param sharingEnabled whether the "Send / share note" action is available.
 * @param showNoteDescription whether the note body preview is shown on Home cards.
 * @param notePreviewLines how many body lines to show in a note preview (grid view).
 * @param appLockEnabled whether the app asks for the passcode after leaving the app.
 * @param passcodeHash Base64 PBKDF2 hash of the passcode; empty when no passcode is set.
 * @param passcodeSalt Base64 salt paired with [passcodeHash]; empty when no passcode is set.
 * @param biometricUnlockEnabled whether fingerprint/face may be used instead of typing the passcode.
 */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DEFAULT,
    val latinFont: AppFontFamily = AppFontFamily.DEFAULT,
    val persianFont: PersianFont = PersianFont.DEFAULT,
    val languageTag: String = AppLanguage.DEFAULT.tag,
    val sharingEnabled: Boolean = true,
    val showNoteDescription: Boolean = true,
    val notePreviewLines: Int = DEFAULT_PREVIEW_LINES,
    val appLockEnabled: Boolean = false,
    val passcodeHash: String = "",
    val passcodeSalt: String = "",
    val biometricUnlockEnabled: Boolean = false,
) {
    val language: AppLanguage get() = AppLanguage.fromTag(languageTag)

    /** True once a passcode has actually been stored. */
    val hasPasscode: Boolean get() = passcodeHash.isNotEmpty() && passcodeSalt.isNotEmpty()

    /**
     * True when the lock should be enforced. Guards against the inconsistent state of the flag
     * being on while no passcode exists, which would otherwise lock the user out permanently.
     */
    val isAppLockActive: Boolean get() = appLockEnabled && hasPasscode

    companion object {
        const val DEFAULT_PREVIEW_LINES = 6
        const val MIN_PREVIEW_LINES = 1
        const val MAX_PREVIEW_LINES = 10

        const val MIN_PASSCODE_LENGTH = 4
        const val MAX_PASSCODE_LENGTH = 6

        val DEFAULT = UserSettings()
    }
}
