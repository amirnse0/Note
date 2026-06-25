package com.abbas.note.feature.note.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbas.note.feature.note.R
import com.abbas.note.feature.note.item.NoteItem
import com.abbas.note.feature.note.presentation.widget.NotesListContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    notes: List<NoteItem>,
    onMenuClick: () -> Unit,
    onEmptyTrashClick: () -> Unit,
    onDeleteForeverClick: (Long) -> Unit,
    onRestoreNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEmptyTrashDialog by remember { mutableStateOf(false) }
    var noteIdToDeleteForever by remember { mutableStateOf<Long?>(null) }
    var noteIdToRestore by remember { mutableStateOf<Long?>(null) }

    // Empty Trash confirmation dialog
    if (showEmptyTrashDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyTrashDialog = false },
            title = { Text(stringResource(R.string.empty_trash_dialog_title)) },
            text = { Text(stringResource(R.string.empty_trash_dialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showEmptyTrashDialog = false
                    onEmptyTrashClick()
                }) {
                    Text(stringResource(R.string.empty_trash_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashDialog = false }) {
                    Text(stringResource(R.string.empty_trash_dialog_cancel))
                }
            }
        )
    }

    // Delete Forever confirmation dialog
    if (noteIdToDeleteForever != null) {
        AlertDialog(
            onDismissRequest = { noteIdToDeleteForever = null },
            title = { Text(stringResource(R.string.delete_forever_dialog_title)) },
            text = { Text(stringResource(R.string.delete_forever_dialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    val id = noteIdToDeleteForever
                    noteIdToDeleteForever = null
                    if (id != null) onDeleteForeverClick(id)
                }) {
                    Text(
                        text = stringResource(R.string.delete_forever_dialog_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { noteIdToDeleteForever = null }) {
                    Text(stringResource(R.string.delete_forever_dialog_cancel))
                }
            }
        )
    }

    // Restore Note confirmation dialog
    if (noteIdToRestore != null) {
        AlertDialog(
            onDismissRequest = { noteIdToRestore = null },
            title = { Text(stringResource(R.string.restore_note_dialog_title)) },
            text = { Text(stringResource(R.string.restore_note_dialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    val id = noteIdToRestore
                    noteIdToRestore = null
                    if (id != null) onRestoreNoteClick(id)
                }) {
                    Text(stringResource(R.string.restore_note_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { noteIdToRestore = null }) {
                    Text(stringResource(R.string.restore_note_dialog_cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.trash_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.open_drawer))
                    }
                },
                actions = {
                    if (notes.isNotEmpty()) {
                        var expanded by remember { mutableStateOf(false) }
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.empty_trash))
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.empty_trash)) },
                                onClick = {
                                    expanded = false
                                    showEmptyTrashDialog = true
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (notes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .padding(bottom = 16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Text(
                    text = stringResource(R.string.trash_empty_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            NotesListContent(
                notes = notes,
                isGridView = false,
                onNoteClick = { noteId -> noteIdToRestore = noteId },
                onNoteLongClick = { noteId -> noteIdToDeleteForever = noteId },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrashScreenPreview() {
    MaterialTheme {
        TrashScreen(
            notes = emptyList(),
            onMenuClick = {},
            onEmptyTrashClick = {},
            onDeleteForeverClick = {},
            onRestoreNoteClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrashScreenWithNotesPreview() {
    val dummyNotes = listOf(
        NoteItem(
            id = 1,
            title = "Deleted Project Ideas",
            content = "1. Note App\n2. Weather App",
            createdAt = com.abbas.note.core.ui.DateTimeUiText.DynamicString("10:00 AM"),
            updatedAt = com.abbas.note.core.ui.DateTimeUiText.DynamicString("10:00 AM"),
            color = 0xFFFFFFFF.toInt()
        ),
        NoteItem(
            id = 2,
            title = "Deleted Groceries",
            content = "Milk, Eggs, Bread",
            createdAt = com.abbas.note.core.ui.DateTimeUiText.DynamicString("Yesterday"),
            updatedAt = com.abbas.note.core.ui.DateTimeUiText.DynamicString("Yesterday"),
            color = 0xFFFFFFFF.toInt()
        )
    )
    MaterialTheme {
        TrashScreen(
            notes = dummyNotes,
            onMenuClick = {},
            onEmptyTrashClick = {},
            onDeleteForeverClick = {},
            onRestoreNoteClick = {}
        )
    }
}
