package com.abbas.note.feature.note.presentation.widget

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbas.note.core.ui.DateTimeUiText
import com.abbas.note.feature.note.R
import com.abbas.note.feature.note.item.NoteItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSearchBar(
    isGridView: Boolean,
    onToggleGridClick: () -> Unit,
    onSortClick: () -> Unit,
    onMenuClick: () -> Unit,
    searchResults: List<NoteItem>,
    onNoteClick: (Long) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialExpanded: Boolean = false
) {
    var expanded by remember { mutableStateOf(initialExpanded) }

    SearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                query = query,
                onQueryChange = { onQueryChange(it) },
                onSearch = { expanded = false },
                expanded = expanded,
                onExpandedChange = { expanded = it },
                placeholder = { Text(stringResource(R.string.search_your_notes)) },
                leadingIcon = {
                    AnimatedContent(targetState = expanded, label = "SearchBar Leading Icons") { isExpanded ->
                        if (isExpanded) {
                            IconButton(onClick = {
                                expanded = false
                                onQueryChange("")
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            IconButton(onClick = onMenuClick) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        }
                    }
                },
                trailingIcon = {
                    AnimatedContent(targetState = expanded, label = "SearchBar Trailing Icons") { isExpanded ->
                        if (isExpanded) {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        } else {
                            Row {
                                IconButton(onClick = onToggleGridClick) {
                                    Icon(
                                        imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                        contentDescription = "Toggle View"
                                    )
                                }
                                IconButton(onClick = onSortClick) {
                                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort")
                                }
                            }
                        }
                    }
                }
            )
        },
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (expanded) 0.dp else 16.dp,
                vertical = if (expanded) 0.dp else 8.dp
            ),
        windowInsets = androidx.compose.foundation.layout.WindowInsets(0.dp),
        content = {
            NotesListContent(
                notes = searchResults,
                isGridView = isGridView,
                onNoteClick = onNoteClick
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeSearchBarPreview() {
    HomeSearchBar(
        isGridView = true,
        onToggleGridClick = {},
        onSortClick = {},
        onMenuClick = {},
        searchResults = emptyList(),
        onNoteClick = {},
        query = "",
        onQueryChange = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeSearchBarExpandedPreview() {
    val sampleNotes = listOf(
        NoteItem(
            id = 1,
            title = "First Note",
            content = "This is the first note content.",
            color = 0xFFE7ED9B.toInt(),
            updatedAt = DateTimeUiText.DynamicString("Oct 24, 2023"),
            createdAt = DateTimeUiText.DynamicString("Oct 24, 2023")
        ),
        NoteItem(
            id = 2,
            title = "Second Note",
            content = "This is the second note content.",
            color = 0xFFE714FB.toInt(),
            updatedAt = DateTimeUiText.DynamicString("Oct 25, 2023"),
            createdAt = DateTimeUiText.DynamicString("Oct 25, 2023")
        ),
        NoteItem(
            id = 3,
            title = "Third Note",
            content = "This is the third note content.",
            color = 0xFF1714FB.toInt(),
            updatedAt = DateTimeUiText.DynamicString("Oct 26, 2023"),
            createdAt = DateTimeUiText.DynamicString("Oct 26, 2023")
        ),
        NoteItem(
            id = 4,
            title = "Fourth Note",
            content = "This is the fourth note content.",
            color = 0xFF17143B.toInt(),
            updatedAt = DateTimeUiText.DynamicString("Oct 27, 2023"),
            createdAt = DateTimeUiText.DynamicString("Oct 27, 2023")
        )
    )

    HomeSearchBar(
        isGridView = true,
        onToggleGridClick = {},
        onSortClick = {},
        onMenuClick = {},
        searchResults = sampleNotes,
        onNoteClick = {},
        query = "note",
        onQueryChange = {},
        initialExpanded = true
    )
}
