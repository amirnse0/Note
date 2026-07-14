package com.abbas.note.core.model.settings

/**
 * Font family used for the app typography.
 *
 * The first group are built-in Compose font families (no download / no bundled files).
 * The second group are Google downloadable fonts, resolved at runtime by the app module.
 */
enum class AppFontFamily(val isDownloadable: Boolean) {
    SYSTEM(false),
    SERIF(false),
    SANS_SERIF(false),
    MONOSPACE(false),
    CURSIVE(false),

    // Google downloadable fonts
    ROBOTO(true),
    LORA(true),
    MONTSERRAT(true);

    companion object {
        val DEFAULT = SYSTEM

        fun fromName(name: String?): AppFontFamily =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
