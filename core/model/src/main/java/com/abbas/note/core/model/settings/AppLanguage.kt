package com.abbas.note.core.model.settings

/**
 * Languages the user can pick in Settings.
 *
 * [tag] is a BCP-47 language tag applied to the app's locale. An empty tag means
 * "follow the system language".
 */
enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    SPANISH("es"),
    ITALIAN("it"),
    GERMAN("de"),
    PERSIAN("fa"),
    RUSSIAN("ru");

    companion object {
        val DEFAULT = SYSTEM

        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: DEFAULT
    }
}
