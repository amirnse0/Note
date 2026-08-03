package com.abbas.note.core.model.settings

/**
 * Font family used for the app typography in Latin- and Cyrillic-script languages.
 *
 * The first group are built-in Compose font families (no download / no bundled files).
 * The rest are Google downloadable fonts, fetched at runtime and resolved by the app module via
 * [googleFontName] — nothing is bundled in the APK.
 *
 * Every downloadable entry here is chosen to cover **Cyrillic as well as Latin**, so switching the
 * app to Russian never silently falls back to the platform default.
 *
 * @param googleFontName the family name as published on Google Fonts, or null for built-in families.
 */
enum class AppFontFamily(val googleFontName: String? = null) {
    SYSTEM,
    SERIF,
    SANS_SERIF,
    MONOSPACE,
    CURSIVE,

    // Google downloadable fonts (Latin + Cyrillic coverage).
    ROBOTO("Roboto"),
    LORA("Lora"),
    MONTSERRAT("Montserrat"),
    OPEN_SANS("Open Sans"),
    NOTO_SERIF("Noto Serif"),
    PT_SANS("PT Sans"),
    PT_SERIF("PT Serif"),
    NUNITO("Nunito"),
    INTER("Inter"),
    RUBIK("Rubik"),
    MERRIWEATHER("Merriweather"),
    FIRA_SANS("Fira Sans"),
    JETBRAINS_MONO("JetBrains Mono"),
    PLAYFAIR_DISPLAY("Playfair Display");

    /** True when the font has to be downloaded from the Google Fonts provider. */
    val isDownloadable: Boolean get() = googleFontName != null

    companion object {
        val DEFAULT = SYSTEM

        fun fromName(name: String?): AppFontFamily =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
