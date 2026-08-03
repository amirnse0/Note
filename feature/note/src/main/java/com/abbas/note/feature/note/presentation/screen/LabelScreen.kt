package com.abbas.note.feature.note.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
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
fun LabelScreen(
    labelName: String,
    notes: List<NoteItem>,
    isGridView: Boolean,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onToggleGridView: () -> Unit,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onRenameLabel: (String) -> Unit = {},
    onDeleteLabel: () -> Unit = {},
    onAddNote: () -> Unit = {},
    onNoteLongClick: (Long) -> Unit = {},
    showDescription: Boolean = true,
    previewMaxLines: Int = 6
) {
    val emptyMessage = stringResource(R.string.label_empty_message)
    val emptyIcon = Icons.AutoMirrored.Outlined.Label

    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf(labelName) }
    var noteIdToTrash by remember { mutableStateOf<Long?>(null) }
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val displayedNotes = remember(notes, isSearchActive, searchQuery) {
        if (!isSearchActive || searchQuery.isBlank()) notes
        else notes.filter { note ->
            note.title.contains(searchQuery, ignoreCase = true) ||
                    note.content.contains(searchQuery, ignoreCase = true)
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(stringResource(R.string.label_rename_title)) },
            text = {
                TextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameText.isNotBlank() && renameText != labelName) {
                        onRenameLabel(renameText)
                    }
                    showRenameDialog = false
                }) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.label_delete_title)) },
            text = { Text(stringResource(R.string.label_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteLabel()
                    showDeleteDialog = false
                }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Move to Trash confirmation dialog
    if (noteIdToTrash != null) {
        AlertDialog(
            onDismissRequest = { noteIdToTrash = null },
            title = { Text(stringResource(R.string.move_to_trash_dialog_title)) },
            text = { Text(stringResource(R.string.move_to_trash_dialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    val id = noteIdToTrash
                    noteIdToTrash = null
                    if (id != null) onNoteLongClick(id)
                }) {
                    Text(stringResource(R.string.move_to_trash_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { noteIdToTrash = null }) {
                    Text(stringResource(R.string.move_to_trash_dialog_cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(labelName) },
                    navigationIcon = {
                        IconButton(onClick = onMenuClick) {
                            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.open_drawer))
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            isSearchActive = !isSearchActive
                            if (!isSearchActive) searchQuery = ""
                        }) {
                            Icon(
                                if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = stringResource(R.string.search)
                            )
                        }
                        IconButton(onClick = onSortClick) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = stringResource(R.string.sort_by))
                        }
                        IconButton(onClick = onToggleGridView) {
                            Icon(
                                imageVector = if (isGridView) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                                contentDescription = stringResource(R.string.toggle_view)
                            )
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.label_rename_title)) },
                                onClick = {
                                    showMenu = false
                                    renameText = labelName
                                    showRenameDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.label_delete_action)) },
                                onClick = {
                                    showMenu = false
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                )
                AnimatedVisibility(
                    visible = isSearchActive,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.search_your_notes)) },
                        singleLine = true,
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNote) {
                Icon(Icons.Default.Add, contentDescription = "Add note")
            }
        }
    ) { innerPadding ->
        if (displayedNotes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = emptyIcon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .padding(bottom = 16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Text(
                    text = if (isSearchActive && searchQuery.isNotBlank()) "No results for \"$searchQuery\""
                    else emptyMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            NotesListContent(
                notes = displayedNotes,
                isGridView = isGridView,
                onNoteClick = onNoteClick,
                onNoteLongClick = { noteId -> noteIdToTrash = noteId },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                showDescription = showDescription,
                previewMaxLines = previewMaxLines
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LabelScreenPreview() {
    MaterialTheme {
        LabelScreen(
            labelName = "Personal",
            notes = emptyList(),
            isGridView = true,
            onMenuClick = {},
            onSearchClick = {},
            onSortClick = {},
            onToggleGridView = {},
            onNoteClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LabelScreenWithNotesPreview() {
    val dummyNotes = listOf(
        NoteItem(
            id = 1,
            title = "Project Ideas",
            content = "1. Note App\n2. Weather App",
            createdAt = com.abbas.note.core.ui.DateTimeUiText.DynamicString("10:00 AM"),
            updatedAt = com.abbas.note.core.ui.DateTimeUiText.DynamicString("10:00 AM"),
            color = 0xFFFFFFFF.toInt()
        )
    )
    MaterialTheme {
        LabelScreen(
            labelName = "Work",
            notes = dummyNotes,
            isGridView = true,
            onMenuClick = {},
            onSearchClick = {},
            onSortClick = {},
            onToggleGridView = {},
            onNoteClick = {}
        )
    }
}
