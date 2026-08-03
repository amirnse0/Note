package com.abbas.note.feature.note.presentation.screen

import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatClear
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.outlined.AlarmAdd
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import com.abbas.note.core.model.Label
import com.abbas.note.core.model.NoteStatus
import com.abbas.note.core.model.Photo
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.LazyRow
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
import com.abbas.note.core.model.pro.ProLimits

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.toArgb
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun AddNoteScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onShowSnackbar: (String) -> Unit = {},
    noteId: Long? = null,
    defaultLabelName: String? = null,
    folderId: Long = com.abbas.note.core.model.ROOT_FOLDER_ID,
    onRequestUpgrade: () -> Unit = {},
    onExportPdf: (com.abbas.note.core.model.NoteExport) -> Unit = {},
    viewModel: AddNoteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val allLabels by viewModel.allLabels.collectAsStateWithLifecycle()

    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val appSettings by settingsViewModel.settings.collectAsStateWithLifecycle()

    val proViewModel: ProViewModel = hiltViewModel()
    val isPro by proViewModel.isPro.collectAsStateWithLifecycle()

    val folderViewModel: FolderViewModel = hiltViewModel()
    val allFolders by folderViewModel.allFolders.collectAsStateWithLifecycle()
    var showMoveFolderDialog by remember { mutableStateOf(false) }

    // Set when a free user hits a Pro-only limit; shows the upgrade dialog.
    var proDialogFeature by remember { mutableStateOf<String?>(null) }

    // Set when the user long-presses a header photo; shows the delete-confirmation dialog.
    var photoToDelete by remember { mutableStateOf<Photo?>(null) }

    // Set (to the page to open) when the user swipes down on the header; shows the fullscreen viewer.
    var fullscreenInitialPage by remember { mutableStateOf<Int?>(null) }

    // Tracks whether we've already told the user the subtitle limit was reached (avoids repeating it).
    var subtitleLimitNotified by remember { mutableStateOf(false) }

    // Bottom sheet states
    var showMoreSheet by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }
    var showLabelsSheet by remember { mutableStateOf(false) }

    // Formatting tape state
    var showFontTape by remember { mutableStateOf(false) }
    val richTextState = viewModel.richTextState

    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val checklistFocusRequesters = remember { androidx.compose.runtime.mutableStateMapOf<Int, FocusRequester>() }
    var previousChecklistSize by remember { mutableStateOf(0) }

    LaunchedEffect(noteId) {
        viewModel.reset()
        if (noteId != null) {
            viewModel.initialize(noteId)
        } else {
            // New note: put it in the folder it was created from, and pre-select a label if any.
            viewModel.setNoteFolder(folderId)
            if (defaultLabelName != null) {
                viewModel.preSelectLabelByName(defaultLabelName)
            }
        }
        focusRequester.requestFocus()
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    // Snackbar copy is resolved up front: the callbacks below run outside composition (permission
    // results, lifecycle events), where stringResource() cannot be called.
    val noteSavedMessage = stringResource(R.string.snackbar_note_saved)
    val noteArchivedMessage = stringResource(R.string.snackbar_note_archived)
    val noteUnarchivedMessage = stringResource(R.string.snackbar_note_unarchived)
    val noteDiscardedMessage = stringResource(R.string.snackbar_note_discarded)
    val noteTrashedMessage = stringResource(R.string.snackbar_note_trashed)
    val copyCreatedMessage = stringResource(R.string.snackbar_copy_created)
    val cannotCopyEmptyMessage = stringResource(R.string.snackbar_cannot_copy_empty)
    val cannotShareEmptyMessage = stringResource(R.string.snackbar_cannot_share_empty)
    val recordingFailedMessage = stringResource(R.string.snackbar_recording_failed)
    val micPermissionMessage = stringResource(R.string.snackbar_mic_permission_required)
    val newLabelDefaultName = stringResource(R.string.label_new_default_name)

    // Handles a picture's subtitle input: caps the length (the ViewModel truncates) and notifies
    // the user once when they try to type past the limit; resets the notice when back under it.
    val onPhotoSubtitleInput: (Photo, String) -> Unit = { photo, newValue ->
        if (newValue.length > MAX_SUBTITLE_LENGTH) {
            if (!subtitleLimitNotified) {
                // Toast (not snackbar) so the notice draws above the keyboard.
                android.widget.Toast.makeText(
                    context,
                    context.getString(R.string.subtitle_limit_reached),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                subtitleLimitNotified = true
            }
        } else {
            subtitleLimitNotified = false
        }
        viewModel.updatePhotoSubtitle(photo.path, newValue)
    }

    var currentPhotoFile by remember { mutableStateOf<java.io.File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            currentPhotoFile?.let { file ->
                viewModel.addPhoto(file.absolutePath)
            }
        }
    }
    
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.addPhotoFromUri(uri, context)
        }
    }

    var showDrawingScreen by remember { mutableStateOf(false) }
    
    val audioRecorderHelper = remember { AudioRecorderHelper(context) }
    var isRecording by remember { mutableStateOf(false) }
    var currentlyPlayingVoice by remember { mutableStateOf<String?>(null) }
    var isPlaybackPaused by remember { mutableStateOf(false) }
    
    var showConfirmRecordDialog by remember { mutableStateOf(false) }
    var showNameVoiceDialog by remember { mutableStateOf(false) }
    var isRecordingPaused by remember { mutableStateOf(false) }
    var temporaryVoicePath by remember { mutableStateOf<String?>(null) }
    var voiceNameInput by remember { mutableStateOf("") }
    
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (audioRecorderHelper.startRecording() != null) {
                isRecording = true
            } else {
                onShowSnackbar(recordingFailedMessage)
            }
        } else {
            onShowSnackbar(micPermissionMessage)
        }
    }

    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current

    val handleSaveAndExit = {
        val plainText = richTextState.annotatedString.text.trim()
        val htmlContent = if (plainText.isEmpty()) "" else richTextState.toHtml()
        viewModel.updateContent(htmlContent)
        when (viewModel.saveNote()) {
            SaveResult.SAVED -> onShowSnackbar(noteSavedMessage)
            SaveResult.UNCHANGED -> { /* nothing */ }
            SaveResult.EMPTY -> { /* silently discard empty note */ }
        }
    }

    // Keep DisposableEffect always referencing the latest lambda (avoids stale closure)
    val currentHandleSaveAndExit by androidx.compose.runtime.rememberUpdatedState(handleSaveAndExit)

    androidx.activity.compose.BackHandler {
        currentHandleSaveAndExit()
        onBackClick()
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                currentHandleSaveAndExit()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            currentHandleSaveAndExit()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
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
                    IconButton(onClick = { viewModel.togglePin() }) {
                        Icon(
                            if (uiState.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = stringResource(R.string.pin_note)
                        )
                    }
                    if (com.abbas.note.core.common.FeatureFlags.IS_ALARM_ENABLED) {
                        IconButton(onClick = { /* Alarm */ }) {
                            Icon(Icons.Outlined.AlarmAdd, contentDescription = stringResource(R.string.alarm_note))
                        }
                    }
                    if (uiState.status == NoteStatus.ARCHIVED) {
                        IconButton(onClick = {
                            viewModel.unarchiveNote()
                            onShowSnackbar(noteUnarchivedMessage)
                            onBackClick()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Unarchive,
                                contentDescription = stringResource(R.string.unarchive_note)
                            )
                        }
                    } else {
                        IconButton(onClick = {
                            val archived = viewModel.archiveNote()
                            if (archived) {
                                onShowSnackbar(noteArchivedMessage)
                            } else {
                                onShowSnackbar(noteDiscardedMessage)
                            }
                            onBackClick()
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Archive,
                                contentDescription = stringResource(R.string.archive_note)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    // Over a photo header, force black icons (with the light scrim behind them they
                    // stay readable on any image); otherwise use the normal theme color.
                    navigationIconContentColor = if (uiState.photos.isNotEmpty()) Color.Black else MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = if (uiState.photos.isNotEmpty()) Color.Black else MaterialTheme.colorScheme.onSurface,
                    titleContentColor = if (uiState.photos.isNotEmpty()) Color.Black else MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = if (Color(uiState.color) == Color.Transparent) MaterialTheme.colorScheme.surface else Color(uiState.color),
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
                        val h1FontSize = androidx.compose.ui.unit.TextUnit(MaterialTheme.typography.headlineMedium.fontSize.value * 1.5f, MaterialTheme.typography.headlineMedium.fontSize.type)
                        val h2FontSize = androidx.compose.ui.unit.TextUnit(MaterialTheme.typography.headlineMedium.fontSize.value * 1.25f, MaterialTheme.typography.headlineMedium.fontSize.type)
                        val currentSpanStyle = richTextState.currentSpanStyle
                        val isH1 = currentSpanStyle.fontSize.value >= h1FontSize.value * 0.99f && currentSpanStyle.fontSize.value <= h1FontSize.value * 1.01f && currentSpanStyle.fontSize.type == h1FontSize.type
                        val isH2 = currentSpanStyle.fontSize.value >= h2FontSize.value * 0.99f && currentSpanStyle.fontSize.value <= h2FontSize.value * 1.01f && currentSpanStyle.fontSize.type == h2FontSize.type
                        val isNormal = !isH1 && !isH2
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { richTextState.toggleSpanStyleWithWordSelection(SpanStyle(fontSize = h1FontSize)) }) {
                                Text("H1", fontWeight = FontWeight.Bold, color = if (isH1) Color.Black else Color.Gray)
                            }
                            IconButton(onClick = { richTextState.toggleSpanStyleWithWordSelection(SpanStyle(fontSize = h2FontSize)) }) {
                                Text("H2", fontWeight = FontWeight.Bold, color = if (isH2) Color.Black else Color.Gray)
                            }
                            TextButton(onClick = { 
                                richTextState.clearSpanStyleWithWordSelection() 
                            }) {
                                Text(
                                    text = stringResource(R.string.format_normal),
                                    color = if (isNormal) Color.Black else Color.Gray,
                                )
                            }
                            
                            Text("|", modifier = Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            
                            val isBold = currentSpanStyle.fontWeight?.weight?.let { it >= 700 } ?: false
                            val isItalic = currentSpanStyle.fontStyle == FontStyle.Italic
                            val isUnderlined = currentSpanStyle.textDecoration?.contains(TextDecoration.Underline) == true
                            
                            IconButton(onClick = { richTextState.toggleSpanStyleWithWordSelection(SpanStyle(fontWeight = FontWeight.Bold)) }) {
                                Icon(Icons.Default.FormatBold, contentDescription = "Bold", tint = if (isBold) Color.Black else Color.Gray)
                            }
                            IconButton(onClick = { richTextState.toggleSpanStyleWithWordSelection(SpanStyle(fontStyle = FontStyle.Italic)) }) {
                                Icon(Icons.Default.FormatItalic, contentDescription = "Italic", tint = if (isItalic) Color.Black else Color.Gray)
                            }
                            IconButton(onClick = { richTextState.toggleSpanStyleWithWordSelection(SpanStyle(textDecoration = TextDecoration.Underline)) }) {
                                Icon(Icons.Default.FormatUnderlined, contentDescription = "Underline", tint = if (isUnderlined) Color.Black else Color.Gray)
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
        val photoHeaderHeight = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 3).dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Only pad the bottom for the bottom bar; the photo header intentionally sits
                // behind the transparent top app bar so its icons overlay the image (z-axis).
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            if (uiState.photos.isNotEmpty()) {
                NotePhotoHeader(
                    photos = uiState.photos,
                    onPhotoSubtitleChange = onPhotoSubtitleInput,
                    onPhotoLongPress = { photoToDelete = it },
                    onSwipeDown = { fullscreenInitialPage = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(photoHeaderHeight)
                )
            } else {
                // No photos: reserve the top-bar space so the title isn't hidden behind it.
                // Subtitles belong to pictures only, so there's nothing else to show here.
                Spacer(modifier = Modifier.height(innerPadding.calculateTopPadding()))
            }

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
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = androidx.compose.ui.text.input.ImeAction.Next
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            if (uiState.voices.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    uiState.voices.forEach { voice ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isPlaying = currentlyPlayingVoice == voice.path
                                IconButton(
                                    onClick = {
                                        if (isPlaying) {
                                            if (isPlaybackPaused) {
                                                audioRecorderHelper.resumePlaying()
                                                isPlaybackPaused = false
                                            } else {
                                                audioRecorderHelper.pausePlaying()
                                                isPlaybackPaused = true
                                            }
                                        } else {
                                            currentlyPlayingVoice?.let { audioRecorderHelper.stopPlaying() }
                                            currentlyPlayingVoice = voice.path
                                            isPlaybackPaused = false
                                            audioRecorderHelper.startPlaying(voice.path) {
                                                currentlyPlayingVoice = null
                                                isPlaybackPaused = false
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying && !isPlaybackPaused) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying && !isPlaybackPaused) "Pause playing" else "Play voice"
                                    )
                                }
                                if (isPlaying) {
                                    IconButton(
                                        onClick = {
                                            audioRecorderHelper.stopPlaying()
                                            currentlyPlayingVoice = null
                                            isPlaybackPaused = false
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Stop,
                                            contentDescription = "Stop playing"
                                        )
                                    }
                                }
                                Text(
                                    text = voice.name.ifBlank { stringResource(R.string.voice_default_name) },
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IconButton(onClick = {
                                    if (isPlaying) {
                                        audioRecorderHelper.stopPlaying()
                                        currentlyPlayingVoice = null
                                        isPlaybackPaused = false
                                    }
                                    viewModel.removeVoice(voice)
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove voice")
                                }
                            }

                            TextField(
                                value = voice.caption,
                                onValueChange = { viewModel.updateVoiceCaption(voice.path, it) },
                                placeholder = {
                                    Text(
                                        stringResource(R.string.voice_caption_hint),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodySmall,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                )
                            )

                            if (currentlyPlayingVoice == voice.path) {
                                var progress by remember { mutableStateOf(0f) }
                                LaunchedEffect(currentlyPlayingVoice) {
                                    while(currentlyPlayingVoice == voice.path) {
                                        val duration = audioRecorderHelper.getPlayerDuration().toFloat()
                                        val position = audioRecorderHelper.getPlayerPosition().toFloat()
                                        if (duration > 0) {
                                            progress = position / duration
                                        }
                                        kotlinx.coroutines.delay(100)
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.hasCheckboxes) {
                val items = uiState.checklist
                
                LaunchedEffect(items.size) {
                    if (items.size > previousChecklistSize && previousChecklistSize > 0) {
                        // Focus the newly added item
                        val newIndex = items.size - 1
                        checklistFocusRequesters[newIndex]?.requestFocus()
                    }
                    previousChecklistSize = items.size
                }

                items.forEachIndexed { index, item ->
                    val isChecked = item.isChecked
                    val text = item.text
                    
                    val itemFocusRequester = checklistFocusRequesters.getOrPut(index) { FocusRequester() }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                viewModel.updateChecklistItem(index, text, checked)
                            },
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        androidx.compose.foundation.text.BasicTextField(
                            value = text,
                            onValueChange = { newText ->
                                viewModel.updateChecklistItem(index, newText, isChecked)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 4.dp, top = 14.dp)
                                .focusRequester(itemFocusRequester),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                imeAction = androidx.compose.ui.text.input.ImeAction.Next
                            ),
                            keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                                onNext = {
                                    if (index == items.size - 1) {
                                        viewModel.addChecklistItem()
                                    } else {
                                        checklistFocusRequesters[index + 1]?.requestFocus()
                                    }
                                }
                            ),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                textDecoration = if (isChecked) androidx.compose.ui.text.style.TextDecoration.LineThrough 
                                                 else androidx.compose.ui.text.style.TextDecoration.None,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary)
                        )
                        IconButton(
                            onClick = { viewModel.removeChecklistItem(index) },
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove item")
                        }
                    }
                }

            }
            
            RichTextEditor(
                state = richTextState,
                placeholder = { 
                    Text(
                        stringResource(R.string.note_hint),
                        style = MaterialTheme.typography.bodyLarge
                    ) 
                },
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults.richTextEditorColors(
                    containerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
            
            LaunchedEffect(richTextState.annotatedString) {
                val plainText = richTextState.annotatedString.text.trim()
                val htmlContent = if (plainText.isEmpty()) "" else richTextState.toHtml()
                viewModel.updateContent(htmlContent)
            }
            
            if (uiState.selectedLabels.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.selectedLabels.forEach { label ->
                        InputChip(
                            selected = true,
                            onClick = { viewModel.selectLabel(label) },
                            label = { Text(label.name) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove label",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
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
                    modifier = Modifier.clickable { 
                        showMoreSheet = false
                        val deleted = viewModel.deleteNote()
                        if (deleted) {
                            onShowSnackbar(noteTrashedMessage)
                        } else {
                            onShowSnackbar(noteDiscardedMessage)
                        }
                        onBackClick()
                    }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_make_copy)) },
                    leadingContent = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                    modifier = Modifier.clickable { 
                        showMoreSheet = false 
                        if (viewModel.makeCopy()) {
                            onShowSnackbar(copyCreatedMessage)
                            onBackClick()
                        } else {
                            onShowSnackbar(cannotCopyEmptyMessage)
                        }
                    }
                )
                if (appSettings.sharingEnabled) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.action_send)) },
                        leadingContent = { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showMoreSheet = false
                            val shareText = buildString {
                                if (uiState.title.isNotBlank()) append(uiState.title).append("\n\n")
                                if (uiState.content.isNotBlank()) append(uiState.content)
                            }.trim()

                            if (shareText.isNotEmpty()) {
                                val sendIntent = android.content.Intent().apply {
                                    action = android.content.Intent.ACTION_SEND
                                    putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                                context.startActivity(shareIntent)
                            } else {
                                onShowSnackbar(cannotShareEmptyMessage)
                            }
                        }
                    )
                }
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_export_pdf)) },
                    leadingContent = { Icon(Icons.Outlined.PictureAsPdf, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showMoreSheet = false
                        if (!isPro) {
                            proDialogFeature = "pdf"
                        } else {
                            val body = android.text.Html
                                .fromHtml(uiState.content, android.text.Html.FROM_HTML_MODE_COMPACT)
                                .toString()
                                .trim()
                            onExportPdf(
                                com.abbas.note.core.model.NoteExport(
                                    title = uiState.title,
                                    body = body,
                                    images = uiState.photos.map {
                                        com.abbas.note.core.model.NoteExport.Image(it.path, it.subtitle)
                                    },
                                )
                            )
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_move_to_folder)) },
                    leadingContent = { Icon(Icons.Outlined.DriveFileMove, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showMoreSheet = false
                        showMoveFolderDialog = true
                    }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_labels)) },
                    leadingContent = { Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showMoreSheet = false
                        showLabelsSheet = true
                    }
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
                    modifier = Modifier.clickable {
                        showAttachmentSheet = false
                        if (!ProLimits.canAddPhoto(isPro, uiState.photos.size)) {
                            proDialogFeature = "photo"
                        } else {
                            val photoFile = java.io.File.createTempFile("photo_", ".jpg", context.filesDir)
                            val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                            currentPhotoFile = photoFile
                            cameraLauncher.launch(uri)
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_add_image)) },
                    leadingContent = { Icon(Icons.Outlined.Image, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showAttachmentSheet = false
                        if (!ProLimits.canAddPhoto(isPro, uiState.photos.size)) {
                            proDialogFeature = "photo"
                        } else {
                            galleryLauncher.launch("image/*")
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_drawing)) },
                    leadingContent = { Icon(Icons.Outlined.Brush, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showAttachmentSheet = false
                        if (!ProLimits.canAddPhoto(isPro, uiState.photos.size)) {
                            proDialogFeature = "photo"
                        } else {
                            showDrawingScreen = true
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_recording)) },
                    leadingContent = { Icon(Icons.Default.Mic, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showAttachmentSheet = false
                        if (!ProLimits.canAddVoice(isPro, uiState.voices.size)) {
                            proDialogFeature = "voice"
                        } else {
                            showConfirmRecordDialog = true
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text(if (uiState.hasCheckboxes) stringResource(R.string.action_checkboxes) else stringResource(R.string.action_checkboxes)) },
                    leadingContent = { Icon(Icons.Default.CheckBox, contentDescription = null) },
                    modifier = Modifier.clickable { 
                        showAttachmentSheet = false
                        val plainText = richTextState.annotatedString.text
                        viewModel.toggleCheckboxes(plainText)
                    }
                )
            }
        }
    }

    if (proDialogFeature != null) {
        val message = when (proDialogFeature) {
            "voice" -> stringResource(R.string.pro_dialog_message_voice)
            "pdf" -> stringResource(R.string.pro_dialog_message_pdf)
            else -> stringResource(R.string.pro_dialog_message_photo)
        }
        AlertDialog(
            onDismissRequest = { proDialogFeature = null },
            icon = { Icon(Icons.Default.Star, contentDescription = null) },
            title = { Text(stringResource(R.string.pro_dialog_title)) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = {
                    proDialogFeature = null
                    onRequestUpgrade()
                }) {
                    Text(stringResource(R.string.pro_dialog_upgrade))
                }
            },
            dismissButton = {
                TextButton(onClick = { proDialogFeature = null }) {
                    Text(stringResource(R.string.pro_dialog_later))
                }
            }
        )
    }

    if (showMoveFolderDialog) {
        AlertDialog(
            onDismissRequest = { showMoveFolderDialog = false },
            title = { Text(stringResource(R.string.action_move_to_folder)) },
            text = {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    // "No folder" (root) option.
                    ListItem(
                        leadingContent = { Icon(Icons.Outlined.FolderOff, contentDescription = null) },
                        headlineContent = { Text(stringResource(R.string.folder_none)) },
                        trailingContent = {
                            if (uiState.folderId == com.abbas.note.core.model.ROOT_FOLDER_ID) {
                                Icon(Icons.Default.Check, contentDescription = null)
                            }
                        },
                        modifier = Modifier.clickable {
                            viewModel.setNoteFolder(com.abbas.note.core.model.ROOT_FOLDER_ID)
                            showMoveFolderDialog = false
                            onShowSnackbar(context.getString(R.string.note_moved))
                        }
                    )
                    allFolders.forEach { folder ->
                        ListItem(
                            leadingContent = { Icon(Icons.Outlined.Folder, contentDescription = null) },
                            headlineContent = { Text(folder.name, maxLines = 1) },
                            trailingContent = {
                                if (uiState.folderId == folder.id) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                }
                            },
                            modifier = Modifier.clickable {
                                viewModel.setNoteFolder(folder.id)
                                showMoveFolderDialog = false
                                onShowSnackbar(context.getString(R.string.note_moved))
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoveFolderDialog = false }) {
                    Text(stringResource(R.string.settings_close))
                }
            }
        )
    }

    if (photoToDelete != null) {
        AlertDialog(
            onDismissRequest = { photoToDelete = null },
            title = { Text(stringResource(R.string.delete_picture_title)) },
            text = { Text(stringResource(R.string.delete_picture_message)) },
            confirmButton = {
                TextButton(onClick = {
                    photoToDelete?.let { viewModel.removePhoto(it) }
                    photoToDelete = null
                }) {
                    Text(stringResource(R.string.delete_picture_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { photoToDelete = null }) {
                    Text(stringResource(R.string.delete_picture_cancel))
                }
            }
        )
    }

    val fullscreenPage = fullscreenInitialPage
    if (fullscreenPage != null && uiState.photos.isNotEmpty()) {
        FullscreenPhotoViewer(
            photos = uiState.photos,
            initialPage = fullscreenPage.coerceIn(0, uiState.photos.lastIndex),
            onDismiss = { fullscreenInitialPage = null }
        )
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
                    text = stringResource(R.string.sheet_color_title),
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

    if (showLabelsSheet) {
        var searchQuery by remember { mutableStateOf("") }
        val filteredLabels = remember(allLabels, searchQuery) {
            if (searchQuery.isBlank()) allLabels
            else allLabels.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
        val exactMatchExists = remember(allLabels, searchQuery) {
            allLabels.any { it.name.equals(searchQuery, ignoreCase = true) }
        }

        ModalBottomSheet(
            onDismissRequest = { showLabelsSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = stringResource(R.string.sheet_label_note_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.createAndSelectLabel(newLabelDefaultName)
                        }
                        .padding(vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.label_add_new),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // Search/Create Text Field
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.label_name_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Create new label button if query is not blank and does not exist exactly
                if (searchQuery.isNotBlank() && !exactMatchExists) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.createAndSelectLabel(searchQuery)
                                searchQuery = ""
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.label_create_named, searchQuery),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp) // Limit height so it doesn't expand too much
                ) {
                    items(filteredLabels, key = { it.id }) { label ->
                        val isSelected = uiState.selectedLabels.contains(label)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectLabel(label) }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { viewModel.selectLabel(label) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = label.name,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDrawingScreen) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showDrawingScreen = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            DrawingScreen(
                onDismiss = { showDrawingScreen = false },
                onSaveDrawing = { path ->
                    viewModel.addPhoto(path)
                    showDrawingScreen = false
                }
            )
        }
    }

    if (showConfirmRecordDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmRecordDialog = false },
            title = { Text(stringResource(R.string.record_dialog_title)) },
            text = { Text(stringResource(R.string.record_dialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmRecordDialog = false
                    val permission = androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.RECORD_AUDIO
                    )
                    if (permission == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        if (audioRecorderHelper.startRecording() != null) {
                            isRecording = true
                            isRecordingPaused = false
                        } else {
                            onShowSnackbar(recordingFailedMessage)
                        }
                    } else {
                        recordAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                    }
                }) {
                    Text(stringResource(R.string.record_dialog_start))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmRecordDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showNameVoiceDialog) {
        AlertDialog(
            onDismissRequest = { 
                showNameVoiceDialog = false
                temporaryVoicePath?.let { java.io.File(it).delete() }
                temporaryVoicePath = null
            },
            title = { Text(stringResource(R.string.voice_name_dialog_title)) },
            text = {
                TextField(
                    value = voiceNameInput,
                    onValueChange = { voiceNameInput = it },
                    placeholder = { Text(stringResource(R.string.voice_name_hint)) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showNameVoiceDialog = false
                    temporaryVoicePath?.let { path ->
                        viewModel.addVoice(path, voiceNameInput)
                    }
                    temporaryVoicePath = null
                }) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNameVoiceDialog = false
                    temporaryVoicePath?.let { java.io.File(it).delete() }
                    temporaryVoicePath = null
                }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (isRecording) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { /* disable dismiss */ },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).padding(bottom = 8.dp),
                        tint = if (isRecordingPaused) Color.Gray else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isRecordingPaused) {
                            stringResource(R.string.recording_paused)
                        } else {
                            stringResource(R.string.recording_in_progress)
                        },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(onClick = {
                            val file = audioRecorderHelper.stopRecording()
                            if (file != null && file.exists()) {
                                file.delete()
                            }
                            isRecording = false
                            isRecordingPaused = false
                        }) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        IconButton(onClick = {
                            if (isRecordingPaused) {
                                audioRecorderHelper.resumeRecording()
                                isRecordingPaused = false
                            } else {
                                audioRecorderHelper.pauseRecording()
                                isRecordingPaused = true
                            }
                        }) {
                            Icon(
                                if (isRecordingPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (isRecordingPaused) "Resume" else "Pause"
                            )
                        }
                        Button(onClick = {
                            val file = audioRecorderHelper.stopRecording()
                            if (file != null) {
                                temporaryVoicePath = file.absolutePath
                                voiceNameInput = ""
                                showNameVoiceDialog = true
                            }
                            isRecording = false
                            isRecordingPaused = false
                        }) {
                            Text(stringResource(R.string.recording_stop_and_save))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-bleed photo header shown at the top of the note editor.
 * Photos are shown in a horizontal pager (slide); a single photo fills the area, multiple photos
 * can be swiped with a page indicator. Long-pressing a photo requests its deletion.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotePhotoHeader(
    photos: List<Photo>,
    onPhotoSubtitleChange: (photo: Photo, subtitle: String) -> Unit,
    onPhotoLongPress: (Photo) -> Unit,
    onSwipeDown: (page: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { photos.size })
    // The subtitle belongs to whichever picture is currently shown.
    val currentPhoto = photos.getOrNull(pagerState.currentPage)
    Box(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val photo = photos[page]
            AsyncImage(
                model = java.io.File(photo.path),
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    // Swipe down on the photo to open it fullscreen.
                    .pointerInput(photos.size) {
                        var accumulated = 0f
                        detectVerticalDragGestures(
                            onDragStart = { accumulated = 0f },
                            onDragEnd = {
                                if (accumulated > 120f) onSwipeDown(pagerState.currentPage)
                            }
                        ) { change, dragAmount ->
                            accumulated += dragAmount
                            change.consume()
                        }
                    }
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { onPhotoLongPress(photo) }
                    )
            )
        }

        // Light scrim under the transparent top app bar so the black icons stay legible on any image.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )

        // Dark scrim at the bottom so the overlaid subtitle stays readable on any image.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.BottomCenter)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                    )
                )
        )

        // Subtitle overlaid on the bottom of the pictures, with the page indicator beneath it.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            TextField(
                value = currentPhoto?.subtitle ?: "",
                onValueChange = { newValue ->
                    currentPhoto?.let { onPhotoSubtitleChange(it, newValue) }
                },
                enabled = currentPhoto != null,
                placeholder = {
                    Text(
                        stringResource(R.string.note_subtitle_hint),
                        style = MaterialTheme.typography.titleSmall
                    )
                },
                textStyle = MaterialTheme.typography.titleSmall,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color.White,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = Color.White,
                    focusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                    disabledPlaceholderColor = Color.White.copy(alpha = 0.7f)
                )
            )

            if (photos.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(photos.size) { index ->
                        val selected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (selected) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White else Color.White.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Fullscreen photo viewer shown when the user swipes down on the header. Photos are shown fit-to-screen
 * on a black background, swipeable between them, with a close button and swipe-down / back to dismiss.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FullscreenPhotoViewer(
    photos: List<Photo>,
    initialPage: Int,
    onDismiss: () -> Unit
) {
    // Drives the open/close animation: starts hidden, animates in on first composition.
    val transitionState = remember { MutableTransitionState(false).apply { targetState = true } }

    // Remove the dialog only once the closing animation has fully played out.
    LaunchedEffect(transitionState.isIdle) {
        if (transitionState.isIdle && !transitionState.targetState) {
            onDismiss()
        }
    }
    val requestClose: () -> Unit = { transitionState.targetState = false }

    Dialog(
        onDismissRequest = requestClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // Fade the black backdrop in/out alongside the image zoom.
        val backgroundAlpha by animateFloatAsState(
            targetValue = if (transitionState.targetState) 1f else 0f,
            animationSpec = tween(durationMillis = 250),
            label = "viewerBackground"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = backgroundAlpha))
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(250)) + scaleIn(initialScale = 0.82f, animationSpec = tween(250)),
                exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.82f, animationSpec = tween(200))
            ) {
                val pagerState = rememberPagerState(
                    initialPage = initialPage,
                    pageCount = { photos.size }
                )
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            var accumulated = 0f
                            detectVerticalDragGestures(
                                onDragStart = { accumulated = 0f },
                                onDragEnd = { if (accumulated > 150f) requestClose() }
                            ) { change, dragAmount ->
                                accumulated += dragAmount
                                change.consume()
                            }
                        }
                ) { page ->
                    val photo = photos[page]
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = java.io.File(photo.path),
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        // The picture's own subtitle, shown over the bottom of the image.
                        if (photo.subtitle.isNotBlank()) {
                            Text(
                                text = photo.subtitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.6f)
                                            )
                                        )
                                    )
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = requestClose,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(8.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = stringResource(R.string.navigate_up),
                    tint = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddNoteScreenPreview() {
    MaterialTheme {
        AddNoteScreen(
            onBackClick = {}
        )
    }
}
