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
 * @param notePreviewLines body lines to show in a grid note preview; see [effectivePreviewLines].
 * @param noteLayout staggered grid or single-column list; also driven by the top-bar toggle.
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
    val noteLayout: NoteLayout = NoteLayout.DEFAULT,
    val appLockEnabled: Boolean = false,
    val passcodeHash: String = "",
    val passcodeSalt: String = "",
    val biometricUnlockEnabled: Boolean = false,
) {
    val language: AppLanguage get() = AppLanguage.fromTag(languageTag)

    /**
     * Lines actually rendered in a note preview.
     *
     * Row cards are single-line by design, so the list layout pins this to 1 rather than
     * overwriting [notePreviewLines] — switching back to grid restores whatever the user picked.
     */
    val effectivePreviewLines: Int
        get() = if (noteLayout == NoteLayout.LIST) LIST_PREVIEW_LINES else notePreviewLines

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

        /** Preview lines forced by the list layout, where cards are a single row. */
        const val LIST_PREVIEW_LINES = 1

        const val MIN_PASSCODE_LENGTH = 4
        const val MAX_PASSCODE_LENGTH = 6

        val DEFAULT = UserSettings()
    }
}
