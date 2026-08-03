package com.abbas.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abbas.note.feature.note.item.LabelItem
import com.abbas.note.feature.note.presentation.screen.ArchiveScreen
import com.abbas.note.feature.note.presentation.screen.TrashScreen
import com.abbas.note.feature.note.item.asUiModel
import com.abbas.note.feature.note.presentation.widget.DrawerRoute
import com.abbas.note.feature.note.presentation.widget.HomeSearchBar
import com.abbas.note.feature.note.presentation.widget.NoteNavigationDrawer
import com.abbas.note.feature.note.presentation.widget.NotesListContent
import com.abbas.note.feature.note.security.AppLockState
import com.abbas.note.feature.note.security.LockScreen
import com.abbas.notes.ui.theme.NotesTheme
import com.abbas.notes.ui.theme.toFontFamily
import com.abbas.notes.util.wrapWithLocale
import com.abbas.notes.billing.BazaarBillingManager
import com.abbas.core.data.reopsitory.ProRepository
import com.abbas.core.data.reopsitory.SettingsKeys
import com.abbas.core.data.reopsitory.userSettingsDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

import android.content.Context
import androidx.compose.runtime.LaunchedEffect
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import javax.inject.Inject
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // The locale tag applied to this activity in attachBaseContext; used to detect language changes.
    private var appliedLanguageTag: String = ""

    @Inject
    lateinit var proRepository: ProRepository

    private lateinit var billingManager: BazaarBillingManager

    override fun attachBaseContext(newBase: Context) {
        val tag = runBlocking {
            newBase.userSettingsDataStore.data.first()[SettingsKeys.LANGUAGE_TAG] ?: ""
        }
        appliedLanguageTag = tag
        super.attachBaseContext(newBase.wrapWithLocale(tag))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        billingManager = BazaarBillingManager(
            context = applicationContext,
            proRepository = proRepository,
        )
        billingManager.connect()
        setContent {
            val settingsViewModel: com.abbas.note.feature.note.presentation.screen.SettingsViewModel = hiltViewModel()
            val appSettings by settingsViewModel.settings.collectAsStateWithLifecycle()

            // When the persisted language differs from what's applied, recreate to re-run attachBaseContext.
            LaunchedEffect(appSettings.languageTag) {
                if (appSettings.languageTag != appliedLanguageTag) {
                    // This recreate() triggers onStop, which must not be mistaken for the user
                    // leaving the app and re-lock a session they already unlocked.
                    AppLockState.keepUnlockedAcrossRecreate()
                    recreate()
                }
            }

            // Block screenshots and hide the app content in the recents preview while a lock is set.
            LaunchedEffect(appSettings.isAppLockActive) {
                if (appSettings.isAppLockActive) {
                    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            NotesTheme(
                themeMode = appSettings.themeMode,
                latinFont = appSettings.latinFont,
                persianFont = appSettings.persianFont
            ) {
                // Gate everything behind the passcode. Rendered inside the theme so the lock screen
                // still honours the user's colors/fonts, and before any note data is composed.
                if (appSettings.isAppLockActive && !AppLockState.isUnlocked) {
                    LockScreen(
                        passcodeHash = appSettings.passcodeHash,
                        passcodeSalt = appSettings.passcodeSalt,
                        biometricEnabled = appSettings.biometricUnlockEnabled,
                        onUnlocked = { AppLockState.unlock() },
                    )
                    return@NotesTheme
                }

                // Resolved during composition; the snackbar is shown from a coroutine where
                // stringResource() is not available.
                val noteTrashedMessage =
                    stringResource(com.abbas.note.feature.note.R.string.snackbar_note_trashed)

                // Derived from settings rather than held locally, so the top-bar toggle and the
                // Settings row are the same value and the choice survives leaving the app.
                val isGridView = appSettings.noteLayout.isGrid
                val toggleLayout: () -> Unit = {
                    settingsViewModel.setNoteLayout(
                        com.abbas.note.core.model.settings.NoteLayout.fromIsGrid(!isGridView)
                    )
                }

                var currentRoute by remember { mutableStateOf<DrawerRoute>(DrawerRoute.Notes) }
                var showSortSheet by remember { mutableStateOf(false) }
                var sortOption by remember { mutableStateOf(com.abbas.note.feature.note.presentation.widget.SortOption.DATE_MODIFIED_DESC) }
                var noteToDeleteId by remember { mutableStateOf<Long?>(null) }
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }

                // System back: close the drawer if open, otherwise return to the notes list (home)
                // from any other screen instead of exiting the app. Only the notes list (with the
                // drawer closed) lets back exit. The note editor keeps its own back handling (save),
                // which takes precedence while it is on screen.
                androidx.activity.compose.BackHandler(
                    enabled = drawerState.isOpen || currentRoute != DrawerRoute.Notes
                ) {
                    if (drawerState.isOpen) {
                        scope.launch { drawerState.close() }
                    } else {
                        currentRoute = DrawerRoute.Notes
                    }
                }

                val homeViewModel: com.abbas.note.feature.note.presentation.screen.HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
                val trashViewModel: com.abbas.note.feature.note.presentation.screen.TrashViewModel = androidx.hilt.navigation.compose.hiltViewModel()
                val allNotes by homeViewModel.notes.collectAsStateWithLifecycle()
                val searchQuery by homeViewModel.searchQuery.collectAsStateWithLifecycle()
                val searchResults by homeViewModel.searchResults.collectAsStateWithLifecycle()

                val allLabelsDb by homeViewModel.labels.collectAsStateWithLifecycle()
                val crossRefs by homeViewModel.noteLabelCrossRefs.collectAsStateWithLifecycle()

                val labels = remember(allLabelsDb) {
                    allLabelsDb.map { LabelItem(it.id, it.name) }
                }

                val displayedNotes = remember(allNotes, currentRoute, sortOption, allLabelsDb, crossRefs) {
                    val filtered = when (currentRoute) {
                        DrawerRoute.Archive -> allNotes.filter { it.status == com.abbas.note.core.model.NoteStatus.ARCHIVED }
                        DrawerRoute.Trash -> allNotes.filter { it.status == com.abbas.note.core.model.NoteStatus.DELETED }
                        is DrawerRoute.Label -> {
                            val labelName = (currentRoute as DrawerRoute.Label).name
                            val labelId = allLabelsDb.find { it.name.equals(labelName, ignoreCase = true) }?.id
                            if (labelId != null) {
                                val matchingNoteIds = crossRefs.filter { it.second == labelId }.map { it.first }.toSet()
                                allNotes.filter { it.id in matchingNoteIds && it.status == com.abbas.note.core.model.NoteStatus.NORMAL }
                            } else {
                                emptyList()
                            }
                        }
                        else -> allNotes.filter { it.status == com.abbas.note.core.model.NoteStatus.NORMAL }
                    }
                    val sorted = when (sortOption) {
                        com.abbas.note.feature.note.presentation.widget.SortOption.DATE_CREATED_ASC -> filtered.sortedBy { it.createdAt }
                        com.abbas.note.feature.note.presentation.widget.SortOption.DATE_CREATED_DESC -> filtered.sortedByDescending { it.createdAt }
                        com.abbas.note.feature.note.presentation.widget.SortOption.DATE_MODIFIED_ASC -> filtered.sortedBy { it.updatedAt }
                        com.abbas.note.feature.note.presentation.widget.SortOption.DATE_MODIFIED_DESC -> filtered.sortedByDescending { it.updatedAt }
                    }
                    sorted.map { it.asUiModel() }
                }

                val closeDrawer: () -> Unit = {
                    scope.launch {
                        delay(200)
                        drawerState.close()
                    }
                }

                NoteNavigationDrawer(
                    drawerState = drawerState,
                    currentRoute = currentRoute,
                    labels = labels.map { it.name },
                    onLabelClick = { labelName ->
                        currentRoute = DrawerRoute.Label(labelName)
                        closeDrawer()
                    },
                    onNotesClick = {
                        currentRoute = DrawerRoute.Notes
                        closeDrawer()
                    },
                    onFoldersClick = {
                        currentRoute = DrawerRoute.Folders
                        closeDrawer()
                    },
                    onEditLabelsClick = {
                        currentRoute = DrawerRoute.EditLabels(startInCreateMode = false)
                        closeDrawer()
                    },
                    onCreateLabelClick = {
                        currentRoute = DrawerRoute.EditLabels(startInCreateMode = true)
                        closeDrawer()
                    },
                    onArchiveClick = {
                        currentRoute = DrawerRoute.Archive
                        closeDrawer()
                    },
                    onTrashClick = {
                        currentRoute = DrawerRoute.Trash
                        closeDrawer()
                    },
                    onSettingsClick = {
                        currentRoute = DrawerRoute.Settings
                        closeDrawer()
                    },
                    onAboutUsClick = {
                        currentRoute = DrawerRoute.AboutUs
                        closeDrawer()
                    }
                ) {
                    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
                        when (currentRoute) {
                            DrawerRoute.Archive -> {
                                ArchiveScreen(
                                    notes = displayedNotes,
                                    isGridView = isGridView,
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onSearchClick = {},
                                    onSortClick = { showSortSheet = true },
                                    onToggleGridView = toggleLayout,
                                    onNoteClick = { noteId ->
                                        currentRoute = DrawerRoute.AddNote(noteId)
                                    },
                                    onNoteLongClick = { noteId ->
                                        val note = allNotes.find { it.id == noteId }
                                        if (note != null) homeViewModel.deleteNote(note)
                                    },
                                    showDescription = appSettings.showNoteDescription,
                                    previewMaxLines = appSettings.effectivePreviewLines
                                )
                        }
                        DrawerRoute.Trash -> {
                            TrashScreen(
                                notes = displayedNotes,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onEmptyTrashClick = {
                                    trashViewModel.emptyTrash()
                                },
                                onDeleteForeverClick = { noteId ->
                                    val note = allNotes.find { it.id == noteId }
                                    if (note != null) trashViewModel.deleteNoteForever(note)
                                },
                                onRestoreNoteClick = { noteId ->
                                    val note = allNotes.find { it.id == noteId }
                                    if (note != null) trashViewModel.retrieveNote(note)
                                }
                            )
                        }
                        is DrawerRoute.EditLabels -> {
                            com.abbas.note.feature.note.presentation.screen.EditLabelsScreen(
                                labels = labels,
                                startInCreateMode = (currentRoute as DrawerRoute.EditLabels).startInCreateMode,
                                onBackClick = { currentRoute = DrawerRoute.Notes },
                                onCreateLabel = { name ->
                                    homeViewModel.createLabel(name)
                                },
                                onUpdateLabel = { updatedLabel ->
                                    homeViewModel.updateLabel(com.abbas.note.core.model.Label(updatedLabel.id, updatedLabel.name))
                                },
                                onDeleteLabel = { deletedLabel ->
                                    homeViewModel.deleteLabel(com.abbas.note.core.model.Label(deletedLabel.id, deletedLabel.name))
                                }
                            )
                        }
                        is DrawerRoute.Label -> {
                            val labelName = (currentRoute as DrawerRoute.Label).name
                            val label = allLabelsDb.find { it.name.equals(labelName, ignoreCase = true) }

                            com.abbas.note.feature.note.presentation.screen.LabelScreen(
                                labelName = labelName,
                                notes = displayedNotes,
                                isGridView = isGridView,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onSearchClick = {},
                                onSortClick = { showSortSheet = true },
                                onToggleGridView = toggleLayout,
                                onNoteClick = { noteId ->
                                    currentRoute = DrawerRoute.AddNote(noteId = noteId, defaultLabelName = labelName)
                                },
                                onRenameLabel = { newName ->
                                    if (label != null) {
                                        homeViewModel.updateLabel(label.copy(name = newName))
                                        currentRoute = DrawerRoute.Label(newName)
                                    }
                                },
                                onDeleteLabel = {
                                    if (label != null) {
                                        homeViewModel.deleteLabel(label)
                                        currentRoute = DrawerRoute.Notes
                                    }
                                },
                                onAddNote = {
                                    currentRoute = DrawerRoute.AddNote(defaultLabelName = labelName)
                                },
                                onNoteLongClick = { noteId ->
                                    val note = allNotes.find { it.id == noteId }
                                    if (note != null) homeViewModel.deleteNote(note)
                                },
                                showDescription = appSettings.showNoteDescription,
                                previewMaxLines = appSettings.effectivePreviewLines
                            )
                        }
                        DrawerRoute.Folders -> {
                            com.abbas.note.feature.note.presentation.screen.FolderScreen(
                                onOpenNote = { noteId ->
                                    currentRoute = DrawerRoute.AddNote(noteId = noteId, fromFolders = true)
                                },
                                onCreateNote = { folderId ->
                                    currentRoute = DrawerRoute.AddNote(folderId = folderId, fromFolders = true)
                                },
                                onMenuClick = { scope.launch { drawerState.open() } }
                            )
                        }
                        DrawerRoute.Settings -> {
                            com.abbas.note.feature.note.presentation.screen.SettingsScreen(
                                settings = appSettings,
                                onThemeChange = { settingsViewModel.setThemeMode(it) },
                                onLatinFontChange = { settingsViewModel.setLatinFont(it) },
                                onPersianFontChange = { settingsViewModel.setPersianFont(it) },
                                onLanguageChange = { settingsViewModel.setLanguageTag(it.tag) },
                                onSharingChange = { settingsViewModel.setSharingEnabled(it) },
                                onShowDescriptionChange = { settingsViewModel.setShowNoteDescription(it) },
                                onPreviewLinesChange = { settingsViewModel.setNotePreviewLines(it) },
                                onNoteLayoutChange = { settingsViewModel.setNoteLayout(it) },
                                onPasscodeSet = {
                                    settingsViewModel.setPasscode(it)
                                    // The user just proved who they are, so treat this session as
                                    // unlocked; otherwise turning the lock on would eject them to
                                    // the lock screen straight away.
                                    AppLockState.unlock()
                                },
                                onPasscodeCleared = { settingsViewModel.clearPasscode() },
                                onBiometricUnlockChange = { settingsViewModel.setBiometricUnlockEnabled(it) },
                                onBackClick = { currentRoute = DrawerRoute.Notes },
                                // Font resolution lives in the app module (it owns the Google Fonts
                                // provider certs), so the picker gets it injected to draw previews.
                                latinFontResolver = { it.toFontFamily() },
                                persianFontResolver = { it.toFontFamily() }
                            )
                        }
                        is DrawerRoute.AddNote -> {
                            val addNoteRoute = currentRoute as DrawerRoute.AddNote
                            val noteId = addNoteRoute.noteId
                            val defaultLabelName = addNoteRoute.defaultLabelName
                            val fromFolders = addNoteRoute.fromFolders
                            com.abbas.note.feature.note.presentation.screen.AddNoteScreen(
                                noteId = noteId,
                                defaultLabelName = defaultLabelName,
                                folderId = addNoteRoute.folderId,
                                onBackClick = {
                                    currentRoute = when {
                                        fromFolders -> DrawerRoute.Folders
                                        defaultLabelName != null -> DrawerRoute.Label(defaultLabelName)
                                        else -> DrawerRoute.Notes
                                    }
                                },
                                onShowSnackbar = { message ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(message)
                                    }
                                },
                                onRequestUpgrade = { requestProUpgrade() },
                                onExportPdf = { noteExport ->
                                    exportNoteToPdf(
                                        noteExport,
                                        appSettings.latinFont,
                                        appSettings.persianFont,
                                    )
                                }
                            )
                        }
                        else -> {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                floatingActionButton = {
                                    androidx.compose.material3.FloatingActionButton(
                                        onClick = { currentRoute = DrawerRoute.AddNote() },
                                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        androidx.compose.material3.Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Add Note"
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Column(modifier = Modifier.padding(innerPadding)) {
                                    HomeSearchBar(
                                        isGridView = isGridView,
                                        onToggleGridClick = toggleLayout,
                                        onSortClick = { showSortSheet = true },
                                        onMenuClick = {
                                            scope.launch { drawerState.open() }
                                        },
                                        searchResults = searchResults,
                                        onNoteClick = { noteId ->
                                            currentRoute = DrawerRoute.AddNote(noteId)
                                        },
                                        query = searchQuery,
                                        onQueryChange = homeViewModel::onSearchQueryChange
                                    )
                                    NotesListContent(
                                        notes = displayedNotes,
                                        isGridView = isGridView,
                                        onNoteClick = { noteId ->
                                            currentRoute = DrawerRoute.AddNote(noteId)
                                        },
                                        onNoteLongClick = { noteId ->
                                            noteToDeleteId = noteId
                                        },
                                        modifier = Modifier.weight(1f),
                                        showDescription = appSettings.showNoteDescription,
                                        previewMaxLines = appSettings.effectivePreviewLines
                                    )
                                }
                            }
                        }
                    }
                        // Shared SnackbarHost — visible on all screens
                        androidx.compose.material3.SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.BottomCenter)
                                .navigationBarsPadding(),
                            snackbar = { snackbarData ->
                                val dismissState = androidx.compose.material3.rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value != androidx.compose.material3.SwipeToDismissBoxValue.Settled) {
                                            snackbarData.dismiss()
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                )
                                androidx.compose.material3.SwipeToDismissBox(
                                    state = dismissState,
                                    backgroundContent = {},
                                    content = {
                                        androidx.compose.material3.Snackbar(
                                            snackbarData = snackbarData,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        )
                                    }
                                )
                            }
                        )
                    }
                }

                if (showSortSheet) {
                    com.abbas.note.feature.note.presentation.widget.SortBottomSheet(
                        onDismissRequest = { showSortSheet = false },
                        onSortOptionSelected = { selectedOption ->
                            sortOption = selectedOption
                            showSortSheet = false
                        }
                    )
                }

                if (noteToDeleteId != null) {
                    AlertDialog(
                        onDismissRequest = { noteToDeleteId = null },
                        title = { Text(stringResource(com.abbas.note.feature.note.R.string.delete_note_dialog_title)) },
                        text = { Text(stringResource(com.abbas.note.feature.note.R.string.delete_note_dialog_message)) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                     val id = noteToDeleteId
                                     if (id != null) {
                                         val note = allNotes.find { it.id == id }
                                         if (note != null) {
                                             homeViewModel.deleteNote(note)
                                             scope.launch {
                                                 snackbarHostState.showSnackbar(noteTrashedMessage)
                                             }
                                         }
                                     }
                                     noteToDeleteId = null
                                }
                            ) {
                                Text(stringResource(com.abbas.note.feature.note.R.string.action_delete))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { noteToDeleteId = null }) {
                                Text(stringResource(com.abbas.note.feature.note.R.string.action_cancel))
                            }
                        }
                    )
                }
            }
        }
    }

    /**
     * Re-arm the lock the moment the app leaves the foreground. [isChangingConfigurations] keeps
     * rotations and other config changes from counting as "the user left the app".
     */
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            AppLockState.lock()
        }
    }

    override fun onDestroy() {
        if (::billingManager.isInitialized) {
            billingManager.disconnect()
        }
        super.onDestroy()
    }

    /** Launches the Cafe Bazaar subscription flow and reports the outcome via a toast. */
    fun requestProUpgrade() {
        billingManager.subscribeToPro(activityResultRegistry) { success, message ->
            val text = when {
                success -> getString(com.abbas.note.feature.note.R.string.pro_purchase_success)
                message == BazaarBillingManager.MESSAGE_CANCELED ->
                    getString(com.abbas.note.feature.note.R.string.pro_purchase_canceled)
                message == BazaarBillingManager.MESSAGE_NOT_CONNECTED ->
                    getString(com.abbas.note.feature.note.R.string.pro_billing_unavailable)
                else -> getString(com.abbas.note.feature.note.R.string.pro_purchase_failed)
            }
            android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_LONG).show()
        }
    }

    /** Renders the note to a PDF off the main thread, then opens the system share sheet. */
    private fun exportNoteToPdf(
        noteExport: com.abbas.note.core.model.NoteExport,
        latinFont: com.abbas.note.core.model.settings.AppFontFamily,
        persianFont: com.abbas.note.core.model.settings.PersianFont,
    ) {
        val isPersian = resources.configuration.locales.get(0).language == "fa"
        Thread {
            val typeface = com.abbas.notes.export.NotePdfExporter.resolveTypeface(
                this, latinFont, persianFont, isPersian,
            )
            val file = com.abbas.notes.export.NotePdfExporter.export(applicationContext, noteExport, typeface)
            runOnUiThread {
                if (file != null) {
                    sharePdf(file)
                } else {
                    android.widget.Toast.makeText(
                        this,
                        getString(com.abbas.note.feature.note.R.string.pdf_export_failed),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }.start()
    }

    private fun sharePdf(file: java.io.File) {
        val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(
            android.content.Intent.createChooser(
                intent,
                getString(com.abbas.note.feature.note.R.string.action_export_pdf),
            ),
        )
    }
}