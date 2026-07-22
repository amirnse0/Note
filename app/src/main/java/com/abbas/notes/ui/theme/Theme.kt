package com.abbas.notes.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.PersianFont
import com.abbas.note.core.model.settings.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

/** Builds a light color scheme from a theme's three seed hues. */
private fun themeLight(primary: Long, secondary: Long, tertiary: Long) = lightColorScheme(
    primary = Color(primary),
    secondary = Color(secondary),
    tertiary = Color(tertiary),
)

/** Builds a dark color scheme from a theme's three seed hues. */
private fun themeDark(primary: Long, secondary: Long, tertiary: Long) = darkColorScheme(
    primary = Color(primary),
    secondary = Color(secondary),
    tertiary = Color(tertiary),
)

// Named color themes (light + dark variants).
private val EmeraldLight = themeLight(0xFF00695C, 0xFF4DB6AC, 0xFFF9A825)
private val EmeraldDark = themeDark(0xFF80CBC4, 0xFF4DB6AC, 0xFFFFD54F)
private val OceanLight = themeLight(0xFF1565C0, 0xFF42A5F5, 0xFF26C6DA)
private val OceanDark = themeDark(0xFF90CAF9, 0xFF64B5F6, 0xFF80DEEA)
private val SunsetLight = themeLight(0xFFE65100, 0xFFFF8A65, 0xFFFFB300)
private val SunsetDark = themeDark(0xFFFFB74D, 0xFFFF8A65, 0xFFFFD54F)
private val RoseLight = themeLight(0xFFC2185B, 0xFFF06292, 0xFFBA68C8)
private val RoseDark = themeDark(0xFFF48FB1, 0xFFF06292, 0xFFCE93D8)
private val VioletLight = themeLight(0xFF6A1B9A, 0xFF9575CD, 0xFF5C6BC0)
private val VioletDark = themeDark(0xFFCE93D8, 0xFFB39DDB, 0xFF9FA8DA)
private val AmberLight = themeLight(0xFFFF8F00, 0xFFFFB300, 0xFF8D6E63)
private val AmberDark = themeDark(0xFFFFD54F, 0xFFFFCA28, 0xFFBCAAA4)
private val ForestLight = themeLight(0xFF2E7D32, 0xFF66BB6A, 0xFF827717)
private val ForestDark = themeDark(0xFFA5D6A7, 0xFF81C784, 0xFFD4E157)
private val CrimsonLight = themeLight(0xFFC62828, 0xFFEF5350, 0xFFEF6C00)
private val CrimsonDark = themeDark(0xFFEF9A9A, 0xFFE57373, 0xFFFFB74D)
private val SlateLight = themeLight(0xFF37474F, 0xFF607D8B, 0xFF00838F)
private val SlateDark = themeDark(0xFFB0BEC5, 0xFF90A4AE, 0xFF4DD0E1)

private fun namedThemeScheme(themeMode: ThemeMode, dark: Boolean): ColorScheme = when (themeMode) {
    ThemeMode.EMERALD -> if (dark) EmeraldDark else EmeraldLight
    ThemeMode.OCEAN -> if (dark) OceanDark else OceanLight
    ThemeMode.SUNSET -> if (dark) SunsetDark else SunsetLight
    ThemeMode.ROSE -> if (dark) RoseDark else RoseLight
    ThemeMode.VIOLET -> if (dark) VioletDark else VioletLight
    ThemeMode.AMBER -> if (dark) AmberDark else AmberLight
    ThemeMode.FOREST -> if (dark) ForestDark else ForestLight
    ThemeMode.CRIMSON -> if (dark) CrimsonDark else CrimsonLight
    ThemeMode.SLATE -> if (dark) SlateDark else SlateLight
    else -> if (dark) DarkColorScheme else LightColorScheme
}

@Composable
fun NotesTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    latinFont: AppFontFamily = AppFontFamily.SYSTEM,
    persianFont: PersianFont = PersianFont.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        else -> systemDark // System and every named theme follow the device light/dark setting.
    }

    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val context = LocalContext.current

    val colorScheme = when (themeMode) {
        // System follows the device and uses Material You dynamic color where available.
        ThemeMode.SYSTEM -> when {
            supportsDynamic && darkTheme -> dynamicDarkColorScheme(context)
            supportsDynamic -> dynamicLightColorScheme(context)
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }
        ThemeMode.LIGHT -> LightColorScheme
        ThemeMode.DARK -> DarkColorScheme
        else -> namedThemeScheme(themeMode, darkTheme)
    }

    // Persian script needs its own font; use the Persian font when the app locale is Persian.
    val isPersian = LocalConfiguration.current.locales.get(0).language == "fa"
    val fontFamily = if (isPersian) persianFont.toFontFamily() else latinFont.toFontFamily()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = notesTypography(fontFamily),
        content = content
    )
}
