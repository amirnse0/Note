package com.abbas.note.core.model.settings

/**
 * Visual theme applied across the whole app.
 *
 * - [SYSTEM] follows the device light/dark setting and uses Material You dynamic color when available.
 * - [LIGHT] / [DARK] force the app's brand palette in the chosen mode.
 * - [CUSTOM] applies an app-defined custom palette (see the design system), following the
 *   system's light/dark setting for its light/dark variant.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    CUSTOM;

    companion object {
        val DEFAULT = SYSTEM

        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
