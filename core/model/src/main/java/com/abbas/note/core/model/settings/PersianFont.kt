package com.abbas.note.core.model.settings

/**
 * Font used when the app is displayed in Persian.
 *
 * Latin fonts (see [AppFontFamily]) don't shape Persian/Arabic script well, so Persian uses its
 * own set of typefaces. [SYSTEM] uses the platform default (which shapes Persian via fallback);
 * the rest are Google downloadable fonts that support the Persian/Arabic script.
 */
enum class PersianFont(val isDownloadable: Boolean) {
    SYSTEM(false),
    VAZIRMATN(true),
    NOTO_NASKH_ARABIC(true),
    MARKAZI_TEXT(true),
    AMIRI(true),
    GULZAR(true);

    companion object {
        val DEFAULT = SYSTEM

        fun fromName(name: String?): PersianFont =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
