package com.abbas.note.feature.note.presentation.widget

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbas.note.core.ui.DateTimeUiText
import com.abbas.note.feature.note.R
import com.abbas.note.feature.note.item.NoteItem

@Composable
fun NotesListContent(
    notes: List<NoteItem>,
    isGridView: Boolean,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onNoteLongClick: (Long) -> Unit = {},
    showDescription: Boolean = true,
    previewMaxLines: Int = 6
) {
    val configuration = LocalConfiguration.current

    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val gridColumns = if (isLandscape) 3 else 2

    if (notes.isEmpty()) {
        androidx.compose.foundation.layout.Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Column(
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                androidx.compose.foundation.Image(
                    imageVector = androidx.compose.material.icons.Icons.Default.List,
                    contentDescription = "Empty Notes",
                    modifier = Modifier.size(120.dp),
                    alpha = 0.5f,
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = androidx.compose.ui.res.stringResource(com.abbas.note.feature.note.R.string.home_empty_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val pinnedNotes = notes.filter { it.isPinned }
    val otherNotes = notes.filter { !it.isPinned }

    if (isGridView) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(gridColumns),
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalItemSpacing = 8.dp
        ) {
            if (pinnedNotes.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Text(
                        text = stringResource(R.string.notes_section_pinned),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(pinnedNotes, key = { it.id }) { note ->
                    NoteGridCard(
                        note = note,
                        onClick = { onNoteClick(note.id) },
                        onLongClick = { onNoteLongClick(note.id) },
                        showDescription = showDescription,
                        previewMaxLines = previewMaxLines
                    )
                }
                if (otherNotes.isNotEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Text(
                            text = stringResource(R.string.notes_section_others),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(otherNotes, key = { it.id }) { note ->
                NoteGridCard(
                    note = note,
                    onClick = { onNoteClick(note.id) },
                    onLongClick = { onNoteLongClick(note.id) },
                    showDescription = showDescription,
                    previewMaxLines = previewMaxLines
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (pinnedNotes.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.notes_section_pinned),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(pinnedNotes, key = { it.id }) { note ->
                    NoteListCard(
                        note = note,
                        onClick = { onNoteClick(note.id) },
                        onLongClick = { onNoteLongClick(note.id) },
                        showDescription = showDescription,
                        previewMaxLines = previewMaxLines
                    )
                }
                if (otherNotes.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.notes_section_others),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(otherNotes, key = { it.id }) { note ->
                NoteListCard(
                    note = note,
                    onClick = { onNoteClick(note.id) },
                    onLongClick = { onNoteLongClick(note.id) },
                    showDescription = showDescription,
                    previewMaxLines = previewMaxLines
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteListCard(
    note: NoteItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    showDescription: Boolean = true,
    previewMaxLines: Int = 6
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(note.color))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val plainText = androidx.compose.runtime.remember(note.content) {
                android.text.Html.fromHtml(note.content, android.text.Html.FROM_HTML_MODE_COMPACT)
                    .toString()
                    .replace("- [ ] ", "- ")
                    .replace("- [x] ", "- ")
                    .trimEnd()
            }

            if (showDescription && note.showContent && plainText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = plainText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = previewMaxLines.coerceAtLeast(1),
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = note.updatedAt.asString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteGridCard(
    note: NoteItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    showDescription: Boolean = true,
    previewMaxLines: Int = 6
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(note.color))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val plainText = androidx.compose.runtime.remember(note.content) {
                android.text.Html.fromHtml(note.content, android.text.Html.FROM_HTML_MODE_COMPACT)
                    .toString()
                    .replace("- [ ] ", "- ")
                    .replace("- [x] ", "- ")
                    .trimEnd()
            }

            if (showDescription && note.showContent && plainText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = plainText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = previewMaxLines.coerceAtLeast(1),
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.updatedAt.asString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

/** Previews */
private val noteSample = NoteItem(
    id = 1,
    title = "Sample Note Title",
    content = "This is a sample content for the note card to demonstrate how it looks with multiple lines of text.",
    color = 0xFFE7ED9B.toInt(),
    updatedAt = DateTimeUiText.DynamicString("Oct 24, 2023"),
    createdAt = DateTimeUiText.DynamicString("Oct 24, 2023")
)
private val notesSample = listOf(
    noteSample,
    noteSample.copy(
        id = 2,
        title = "Second Note",
        color = 0xFFE714FB.toInt(),
        updatedAt = DateTimeUiText.DynamicString("Oct 24, 2025"),
        content = "Contents"
    ),
    noteSample.copy(
        id = 3,
        title = "Third Note",
        color = 0xFF1714FB.toInt(),
        updatedAt = DateTimeUiText.DynamicString("Apr 24, 2025")
    ),
    noteSample.copy(
        id = 4,
        title = "4th Note",
        color = 0xFF17143B.toInt(),
        updatedAt = DateTimeUiText.DynamicString("Apr 27, 2025")
    )
)

@Preview
@Composable
private fun NoteListContentPreview_Grid() {
    NotesListContent(
        notes = notesSample,
        isGridView = true,
        onNoteClick = {}
    )
}

@Preview(device = "spec:parent=pixel_5,orientation=landscape")
@Composable
private fun NoteListContentPreview_Grid_Landscape() {
    NotesListContent(
        notes = notesSample,
        isGridView = true,
        onNoteClick = {}
    )
}

@Preview
@Composable
private fun NoteListContentPreview_List() {
    NotesListContent(
        notes = notesSample,
        isGridView = false,
        onNoteClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun NoteListCardPreview() {
    MaterialTheme {
        NoteListCard(
            note = noteSample,
            onClick = {}
        )
    }
}

@Preview
@Composable
private fun NoteGridCardPreview() {
    NoteGridCard(
        note = noteSample,
        onClick = {}
    )
}
