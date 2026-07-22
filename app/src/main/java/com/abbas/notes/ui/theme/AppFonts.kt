package com.abbas.notes.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.PersianFont
import com.abbas.notes.R

/**
 * Provider for Google's downloadable fonts. Backed by the Google Play Services font provider,
 * so the actual font files are fetched at runtime (nothing is bundled in the APK).
 */
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private fun downloadableFamily(name: String): FontFamily {
    val googleFont = GoogleFont(name)
    return FontFamily(
        Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
        Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
        Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
        Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
    )
}

/**
 * Resolves a settings [AppFontFamily] into a Compose [FontFamily].
 *
 * Built-in families resolve to the platform typefaces (offline, no dependencies). Downloadable
 * families resolve to Google Fonts; if the provider is unavailable the text simply falls back to
 * the platform default without crashing.
 */
fun AppFontFamily.toFontFamily(): FontFamily = when (this) {
    AppFontFamily.SYSTEM -> FontFamily.Default
    AppFontFamily.SERIF -> FontFamily.Serif
    AppFontFamily.SANS_SERIF -> FontFamily.SansSerif
    AppFontFamily.MONOSPACE -> FontFamily.Monospace
    AppFontFamily.CURSIVE -> FontFamily.Cursive
    AppFontFamily.ROBOTO -> downloadableFamily("Roboto")
    AppFontFamily.LORA -> downloadableFamily("Lora")
    AppFontFamily.MONTSERRAT -> downloadableFamily("Montserrat")
}

/** Resolves a Persian [PersianFont] into a Compose [FontFamily] (downloadable Persian fonts). */
fun PersianFont.toFontFamily(): FontFamily = when (this) {
    PersianFont.SYSTEM -> FontFamily.Default
    PersianFont.VAZIRMATN -> downloadableFamily("Vazirmatn")
    PersianFont.NOTO_NASKH_ARABIC -> downloadableFamily("Noto Naskh Arabic")
    PersianFont.MARKAZI_TEXT -> downloadableFamily("Markazi Text")
    PersianFont.AMIRI -> downloadableFamily("Amiri")
    PersianFont.GULZAR -> downloadableFamily("Gulzar")
}
