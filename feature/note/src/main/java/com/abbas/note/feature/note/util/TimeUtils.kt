package com.abbas.note.feature.note.util

import com.abbas.note.core.ui.DateTimeUiText
import com.abbas.note.feature.note.R
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

fun Long.toSmartDateTime(zoneId: ZoneId = ZoneId.systemDefault()): DateTimeUiText {
    val now = ZonedDateTime.now(zoneId)
    val time = ZonedDateTime.ofInstant(Instant.ofEpochMilli(this), zoneId)

    val secondsDiff = ChronoUnit.SECONDS.between(time, now)
    val minutesDiff = ChronoUnit.MINUTES.between(time, now).toInt() // Convert to Int for plurals
    val hoursDiff = ChronoUnit.HOURS.between(time, now)
    val daysDiff = ChronoUnit.DAYS.between(time, now)
    val yearsDiff = ChronoUnit.YEARS.between(time, now)

    return when {
        secondsDiff < 60 -> DateTimeUiText.StringResource(R.string.time_few_seconds)

        minutesDiff < 60 -> DateTimeUiText.PluralResource(
            resId = R.plurals.time_minutes_ago,
            quantity = minutesDiff,
            minutesDiff
        )

        hoursDiff < 24 -> {
            val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
            DateTimeUiText.DynamicString(formatter.format(time))
        }

        daysDiff < 7 -> {
            val formatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
            DateTimeUiText.DynamicString(formatter.format(time))
        }

        yearsDiff < 1 -> {
            val formatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
            DateTimeUiText.DynamicString(formatter.format(time))
        }

        else -> {
            val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
            DateTimeUiText.DynamicString(formatter.format(time))
        }
    }
}