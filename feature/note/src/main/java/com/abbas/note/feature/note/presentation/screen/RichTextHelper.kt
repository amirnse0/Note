package com.abbas.note.feature.note.presentation.screen

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import com.mohamedrejeb.richeditor.model.RichTextState

fun RichTextState.toggleSpanStyleWithWordSelection(spanStyle: SpanStyle) {
    val text = this.annotatedString.text
    val selection = this.selection

    if (selection.collapsed && text.isNotEmpty() && selection.start <= text.length) {
        var start = selection.start
        // Move start backwards to the beginning of the word
        while (start > 0 && text[start - 1].isLetterOrDigit()) {
            start--
        }
        var end = selection.start
        // Move end forwards to the end of the word
        while (end < text.length && text[end].isLetterOrDigit()) {
            end++
        }
        
        if (start < end) {
            // Select the word
            this.selection = TextRange(start, end)
            // Toggle the style on the selected word
            this.toggleSpanStyle(spanStyle)
            // Restore cursor to original position (optional, but good for UX)
            this.selection = TextRange(selection.start, selection.start)
            return
        }
    }
    
    // Fallback to default toggle
    this.toggleSpanStyle(spanStyle)
}

fun RichTextState.clearSpanStyleWithWordSelection() {
    val text = this.annotatedString.text
    val selection = this.selection

    if (selection.collapsed && text.isNotEmpty() && selection.start <= text.length) {
        var start = selection.start
        while (start > 0 && text[start - 1].isLetterOrDigit()) {
            start--
        }
        var end = selection.start
        while (end < text.length && text[end].isLetterOrDigit()) {
            end++
        }
        
        if (start < end) {
            this.selection = TextRange(start, end)
            this.removeSpanStyle(this.currentSpanStyle)
            this.selection = TextRange(selection.start, selection.start)
            return
        }
    }
    
    this.removeSpanStyle(this.currentSpanStyle)
}
