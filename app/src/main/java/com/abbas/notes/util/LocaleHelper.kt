package com.abbas.notes.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Returns a context configured with the given BCP-47 language [tag]. A blank tag means
 * "follow the system language" and returns the receiver unchanged.
 *
 * Applied from [android.app.Activity.attachBaseContext] so string resources and layout direction
 * (e.g. RTL for Persian) reflect the user's chosen language, on API 29+.
 */
fun Context.wrapWithLocale(tag: String): Context {
    if (tag.isBlank()) return this
    val locale = Locale.forLanguageTag(tag)
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}
