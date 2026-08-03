package com.abbas.note.core.model.settings

/**
 * Font used when the app is displayed in Persian.
 *
 * Latin fonts (see [AppFontFamily]) don't shape Persian/Arabic script well, so Persian uses its
 * own set of typefaces. [SYSTEM] uses the platform default (which shapes Persian via fallback);
 * the rest are Google downloadable fonts that support the Persian/Arabic script, resolved by the
 * app module via [googleFontName].
 *
 * @param googleFontName the family name as published on Google Fonts, or null for the system font.
 */
enum class PersianFont(val googleFontName: String? = null) {
    SYSTEM,

    // Text faces — suitable for long-form note bodies.
    VAZIRMATN("Vazirmatn"),
    NOTO_NASKH_ARABIC("Noto Naskh Arabic"),
    NOTO_SANS_ARABIC("Noto Sans Arabic"),
    MARKAZI_TEXT("Markazi Text"),
    AMIRI("Amiri"),
    SCHEHERAZADE_NEW("Scheherazade New"),
    CAIRO("Cairo"),
    TAJAWAL("Tajawal"),
    ALMARAI("Almarai"),

    // Display faces — better for short text; some are decorative.
    GULZAR("Gulzar"),
    NOTO_KUFI_ARABIC("Noto Kufi Arabic"),
    NOTO_NASTALIQ_URDU("Noto Nastaliq Urdu"),
    LALEZAR("Lalezar"),
    MIRZA("Mirza"),
    REEM_KUFI("Reem Kufi"),
    EL_MESSIRI("El Messiri");

    /** True when the font has to be downloaded from the Google Fonts provider. */
    val isDownloadable: Boolean get() = googleFontName != null

    companion object {
        val DEFAULT = SYSTEM

        fun fromName(name: String?): PersianFont =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
