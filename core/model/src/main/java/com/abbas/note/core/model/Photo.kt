package com.abbas.note.core.model

/**
 * A picture attached to a note.
 *
 * @param subtitle caption shown over the picture. It belongs to the picture, so deleting the
 *        picture removes its subtitle along with it.
 */
data class Photo(
    val id: Long = 0,
    val noteId: Long = 0,
    val path: String,
    val subtitle: String = ""
)
