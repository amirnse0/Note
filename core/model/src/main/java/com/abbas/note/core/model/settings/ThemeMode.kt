package com.abbas.note.core.model.settings

/**
 * Visual theme applied across the whole app.
 *
 * - [SYSTEM] follows the device light/dark setting and uses Material You dynamic color when available.
 * - [LIGHT] / [DARK] force the app's default palette in the chosen mode.
 * - The remaining entries are named color themes; each follows the system's light/dark setting for
 *   its light and dark variant.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,

    // Named color themes
    EMERALD,
    OCEAN,
    SUNSET,
    ROSE,
    VIOLET,
    AMBER,
    FOREST,
    CRIMSON,
    SLATE;

    companion object {
        val DEFAULT = SYSTEM

        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
