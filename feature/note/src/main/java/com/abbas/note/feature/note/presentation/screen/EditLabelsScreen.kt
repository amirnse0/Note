package com.abbas.note.feature.note.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbas.note.core.model.Label
import com.abbas.note.feature.note.R
import com.abbas.note.feature.note.item.LabelItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLabelsScreen(
    labels: List<LabelItem>,
    startInCreateMode: Boolean,
    onBackClick: () -> Unit,
    onCreateLabel: (String) -> Unit,
    onUpdateLabel: (LabelItem) -> Unit,
    onDeleteLabel: (LabelItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_labels_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_up)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                CreateLabelRow(
                    startInCreateMode = startInCreateMode,
                    onCreateLabel = onCreateLabel
                )
            }
            items(labels, key = { it.id }) { label ->
                LabelRow(
                    label = label,
                    onUpdateLabel = onUpdateLabel,
                    onDeleteLabel = onDeleteLabel
                )
            }
        }
    }
}

@Composable
fun CreateLabelRow(
    startInCreateMode: Boolean,
    onCreateLabel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isCreating by remember { mutableStateOf(startInCreateMode) }
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isCreating) {
        if (isCreating) {
            focusRequester.requestFocus()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isCreating) {
            IconButton(onClick = {
                isCreating = false
                text = ""
            }) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = stringResource(R.string.clear_text),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                placeholder = { Text(stringResource(R.string.create_new_label)) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (text.isNotBlank()) {
                        onCreateLabel(text)
                        text = ""
                        isCreating = false
                    }
                })
            )

            IconButton(onClick = {
                if (text.isNotBlank()) {
                    onCreateLabel(text)
                    text = ""
                    isCreating = false
                }
            }) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.save_label),
                    tint = if (text.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        } else {
            IconButton(onClick = { isCreating = true }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.create_new_label),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = stringResource(R.string.create_new_label),
                modifier = Modifier
                    .weight(1f)
                    .clickable { isCreating = true }
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )

            // Placeholder to keep alignment
            Spacer(modifier = Modifier.width(48.dp))
        }
    }
}

@Composable
fun LabelRow(
    label: LabelItem,
    onUpdateLabel: (LabelItem) -> Unit,
    onDeleteLabel: (LabelItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf(label.name) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditing) {
        if (isEditing) {
            focusRequester.requestFocus()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isEditing) {
            IconButton(onClick = { onDeleteLabel(label) }) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.delete_label),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (text.isNotBlank() && text != label.name) {
                        onUpdateLabel(label.copy(name = text))
                    }
                    isEditing = false
                })
            )

            IconButton(onClick = {
                if (text.isNotBlank() && text != label.name) {
                    onUpdateLabel(label.copy(name = text))
                }
                isEditing = false
            }) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.save_label),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Label,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = label.name,
                modifier = Modifier
                    .weight(1f)
                    .clickable { isEditing = true }
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                style = MaterialTheme.typography.bodyLarge
            )

            IconButton(onClick = { isEditing = true }) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.edit_label),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditLabelsScreenPreview_Normal() {
    MaterialTheme {
        EditLabelsScreen(
            labels = listOf(
                LabelItem(1, "Personal"),
                LabelItem(2, "Work")
            ),
            startInCreateMode = false,
            onBackClick = {},
            onCreateLabel = {},
            onUpdateLabel = {},
            onDeleteLabel = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EditLabelsScreenPreview_CreateMode() {
    MaterialTheme {
        EditLabelsScreen(
            labels = listOf(
                LabelItem(1, "Personal"),
                LabelItem(2, "Work")
            ),
            startInCreateMode = true,
            onBackClick = {},
            onCreateLabel = {},
            onUpdateLabel = {},
            onDeleteLabel = {}
        )
    }
}
