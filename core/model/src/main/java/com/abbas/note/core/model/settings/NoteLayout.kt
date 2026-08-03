package com.abbas.note.core.model.settings

/**
 * How notes are arranged on the home, archive and label screens.
 *
 * [GRID] is a staggered grid where each card grows to fit its own preview, so cards in a column
 * have different heights. [LIST] is a single full-width column.
 *
 * This is persisted rather than session state: the layout toggle in the top bar writes straight
 * to it, so the app reopens in whatever layout the user last chose.
 */
enum class NoteLayout {
    GRID,
    LIST;

    val isGrid: Boolean get() = this == GRID

    companion object {
        val DEFAULT = GRID

        fun fromName(name: String?): NoteLayout =
            entries.firstOrNull { it.name == name } ?: DEFAULT

        /** Convenience for the top-bar toggle, which thinks in terms of "is grid on?". */
        fun fromIsGrid(isGrid: Boolean): NoteLayout = if (isGrid) GRID else LIST
    }
}
