package com.abbas.note.core.model

/**
 * A note's exportable content, used to render a PDF.
 *
 * @param title the note title.
 * @param body the note body as plain text.
 * @param images the note's pictures, each with its own caption (subtitle).
 */
data class NoteExport(
    val title: String,
    val body: String,
    val images: List<Image>,
) {
    data class Image(val path: String, val caption: String)
}
