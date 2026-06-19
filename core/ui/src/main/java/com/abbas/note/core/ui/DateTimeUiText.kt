package com.abbas.note.core.ui

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

sealed class DateTimeUiText {
    class StringResource(@StringRes val resId: Int, vararg val args: Any) : DateTimeUiText()
    
    class PluralResource(@PluralsRes val resId: Int, val quantity: Int, vararg val args: Any) : DateTimeUiText()
    
    data class DynamicString(val value: String) : DateTimeUiText()

    @Composable
    fun asString(): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> stringResource(id = resId, formatArgs = args)
            is PluralResource -> pluralStringResource(id = resId, count = quantity, formatArgs = args)
        }
    }
}