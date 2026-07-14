package com.abbas.notes.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.abbas.note.core.model.settings.AppFontFamily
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

private val CustomLightColorScheme = lightColorScheme(
    primary = CustomPrimaryLight,
    secondary = CustomSecondaryLight,
    tertiary = CustomTertiaryLight,
    background = CustomBackgroundLight,
    surface = CustomSurfaceLight,
)

private val CustomDarkColorScheme = darkColorScheme(
    primary = CustomPrimaryDark,
    secondary = CustomSecondaryDark,
    tertiary = CustomTertiaryDark,
    background = CustomBackgroundDark,
    surface = CustomSurfaceDark,
)

@Composable
fun NotesTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontFamily: AppFontFamily = AppFontFamily.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM, ThemeMode.CUSTOM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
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
        ThemeMode.CUSTOM -> if (darkTheme) CustomDarkColorScheme else CustomLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = notesTypography(fontFamily.toFontFamily()),
        content = content
    )
}
