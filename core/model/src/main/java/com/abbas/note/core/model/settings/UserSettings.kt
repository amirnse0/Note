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
 */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DEFAULT,
    val latinFont: AppFontFamily = AppFontFamily.DEFAULT,
    val persianFont: PersianFont = PersianFont.DEFAULT,
    val languageTag: String = AppLanguage.DEFAULT.tag,
    val sharingEnabled: Boolean = true,
    val showNoteDescription: Boolean = true,
    val notePreviewLines: Int = DEFAULT_PREVIEW_LINES,
) {
    val language: AppLanguage get() = AppLanguage.fromTag(languageTag)

    companion object {
        const val DEFAULT_PREVIEW_LINES = 6
        const val MIN_PREVIEW_LINES = 1
        const val MAX_PREVIEW_LINES = 10

        val DEFAULT = UserSettings()
    }
}
