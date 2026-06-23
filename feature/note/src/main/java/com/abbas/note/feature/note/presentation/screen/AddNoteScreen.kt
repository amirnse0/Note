package com.abbas.note.feature.note.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.outlined.AlarmAdd
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbas.note.feature.note.R

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.toArgb
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddNoteScreen(
    onBackClick: () -> Unit,
    labels: List<String>, // Passed just for preview/UI purposes for now
    modifier: Modifier = Modifier,
    onShowSnackbar: (String) -> Unit = {},
    viewModel: AddNoteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Bottom sheet states
    var showMoreSheet by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }

    // Formatting tape state
    var showFontTape by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        viewModel.reset()
        focusRequester.requestFocus()
    }

    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val context = androidx.compose.ui.platform.LocalContext.current
    
    var hasShownSavedMessage by remember { mutableStateOf(false) }

    val handleSaveAndExit = {
        if (!hasShownSavedMessage) {
            val saved = viewModel.saveNote()
            if (saved) {
                onShowSnackbar("Note saved")
                hasShownSavedMessage = true
            } else {
                android.widget.Toast.makeText(context, "Empty note can not be saved", android.widget.Toast.LENGTH_SHORT).show()
                hasShownSavedMessage = true
            }
        }
    }

    androidx.activity.compose.BackHandler {
        handleSaveAndExit()
        onBackClick()
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                handleSaveAndExit()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            handleSaveAndExit()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (Color(uiState.color) == Color.Transparent) MaterialTheme.colorScheme.background else Color(uiState.color),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = {
                        handleSaveAndExit()
                        onBackClick()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Pin */ }) {
                        Icon(Icons.Outlined.PushPin, contentDescription = stringResource(R.string.pin_note))
                    }
                    IconButton(onClick = { /* Alarm */ }) {
                        Icon(Icons.Outlined.AlarmAdd, contentDescription = stringResource(R.string.alarm_note))
                    }
                    IconButton(onClick = { /* Archive */ }) {
                        Icon(Icons.Outlined.Archive, contentDescription = stringResource(R.string.archive_screen_title))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = if (Color(uiState.color) == Color.Transparent) MaterialTheme.colorScheme.surface else Color(uiState.color),
                contentPadding = WindowInsets.ime.asPaddingValues() // Adjust for keyboard
            ) {
                if (showFontTape) {
                    // Formatting tape
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { /* H1 */ }) {
                                Text("H1", fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { /* H2 */ }) {
                                Text("H2", fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { /* Aa */ }) {
                                Text("Aa")
                            }
                            
                            Text("|", modifier = Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            
                            IconButton(onClick = { /* Bold */ }) {
                                Icon(Icons.Default.FormatBold, contentDescription = "Bold")
                            }
                            IconButton(onClick = { /* Italic */ }) {
                                Icon(Icons.Default.FormatItalic, contentDescription = "Italic")
                            }
                            IconButton(onClick = { /* Underline */ }) {
                                Icon(Icons.Default.FormatUnderlined, contentDescription = "Underline")
                            }
                        }
                        IconButton(onClick = { showFontTape = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Format")
                        }
                    }
                } else {
                    // Standard bottom bar icons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row {
                            IconButton(onClick = { showAttachmentSheet = true }) {
                                Icon(Icons.Default.AddBox, contentDescription = stringResource(R.string.action_add_attachment))
                            }
                            IconButton(onClick = { showColorSheet = true }) {
                                Icon(Icons.Default.Palette, contentDescription = stringResource(R.string.action_color_palette))
                            }
                            IconButton(onClick = { showFontTape = true }) {
                                Icon(Icons.Default.FormatColorText, contentDescription = stringResource(R.string.action_text_format))
                            }
                        }
                        IconButton(onClick = { showMoreSheet = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.action_more_options))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            TextField(
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                placeholder = { 
                    Text(
                        stringResource(R.string.title_hint),
                        style = MaterialTheme.typography.headlineMedium
                    ) 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                textStyle = MaterialTheme.typography.headlineMedium,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            TextField(
                value = uiState.content,
                onValueChange = { viewModel.updateContent(it) },
                placeholder = { 
                    Text(
                        stringResource(R.string.note_hint),
                        style = MaterialTheme.typography.bodyLarge
                    ) 
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            
            if (labels.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.forEach { label ->
                        InputChip(
                            selected = false,
                            onClick = { /* Remove or action */ },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheets
    val sheetState = rememberModalBottomSheetState()
    
    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_delete)) },
                    leadingContent = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                    modifier = Modifier.clickable { showMoreSheet = false }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_make_copy)) },
                    leadingContent = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                    modifier = Modifier.clickable { showMoreSheet = false }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_send)) },
                    leadingContent = { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null) },
                    modifier = Modifier.clickable { showMoreSheet = false }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_labels)) },
                    leadingContent = { Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = null) },
                    modifier = Modifier.clickable { showMoreSheet = false }
                )
            }
        }
    }

    if (showAttachmentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAttachmentSheet = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_take_photo)) },
                    leadingContent = { Icon(Icons.Default.PhotoCamera, contentDescription = null) },
                    modifier = Modifier.clickable { showAttachmentSheet = false }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_add_image)) },
                    leadingContent = { Icon(Icons.Outlined.Image, contentDescription = null) },
                    modifier = Modifier.clickable { showAttachmentSheet = false }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_drawing)) },
                    leadingContent = { Icon(Icons.Outlined.Brush, contentDescription = null) },
                    modifier = Modifier.clickable { showAttachmentSheet = false }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_recording)) },
                    leadingContent = { Icon(Icons.Default.Mic, contentDescription = null) },
                    modifier = Modifier.clickable { showAttachmentSheet = false }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_checkboxes)) },
                    leadingContent = { Icon(Icons.Default.CheckBox, contentDescription = null) },
                    modifier = Modifier.clickable { showAttachmentSheet = false }
                )
            }
        }
    }

    if (showColorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showColorSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Color",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val colors = listOf(
                        Color.Transparent, // Default
                        Color(0xFFF28B82), // Red
                        Color(0xFFFBBC04), // Orange
                        Color(0xFFFFF475), // Yellow
                        Color(0xFFCCFF90), // Green
                        Color(0xFFA7FFEB), // Teal
                        Color(0xFFCBF0F8), // Blue
                        Color(0xFFAECBFA), // Dark Blue
                        Color(0xFFD7AEFB)  // Purple
                    )
                    
                    colors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (color == Color.Transparent) MaterialTheme.colorScheme.surfaceVariant else color)
                                .clickable {
                                    viewModel.updateColor(color.toArgb())
                                    showColorSheet = false
                                }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddNoteScreenPreview() {
    MaterialTheme {
        AddNoteScreen(
            onBackClick = {},
            labels = listOf("Work", "Ideas")
        )
    }
}
