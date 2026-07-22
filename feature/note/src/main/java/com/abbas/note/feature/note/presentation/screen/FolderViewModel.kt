package com.abbas.note.feature.note.presentation.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abbas.core.data.reopsitory.FolderRepository
import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.model.Folder
import com.abbas.note.core.model.Note
import com.abbas.note.core.model.NoteStatus
import com.abbas.note.core.model.ROOT_FOLDER_ID
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the folder browser (a file-manager over folders and notes). Folder navigation is kept
 * internally as a [path] breadcrumb, so this survives navigating away to the editor and back.
 */
@HiltViewModel
class FolderViewModel @Inject constructor(
    private val folderRepository: FolderRepository,
    private val noteRepository: NoteRepository,
) : ViewModel() {

    // Breadcrumb from root to the current folder. Empty means we're at the root.
    private val _path = MutableStateFlow<List<Folder>>(emptyList())
    val path: StateFlow<List<Folder>> = _path.asStateFlow()

    private fun currentIdOf(path: List<Folder>): Long = path.lastOrNull()?.id ?: ROOT_FOLDER_ID

    /** Id of the folder currently being viewed (root = [ROOT_FOLDER_ID]). */
    fun currentFolderId(): Long = currentIdOf(_path.value)

    @OptIn(ExperimentalCoroutinesApi::class)
    val childFolders: StateFlow<List<Folder>> = _path
        .flatMapLatest { folderRepository.getChildFolders(currentIdOf(it).toInt()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<Note>> = _path
        .flatMapLatest { noteRepository.getNotesInFolder(currentIdOf(it).toInt()) }
        .map { notes -> notes.filter { it.status == NoteStatus.NORMAL } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** All folders, for the "move to folder" picker. */
    val allFolders: StateFlow<List<Folder>> = folderRepository.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Navigation ---

    fun openFolder(folder: Folder) {
        _path.value = _path.value + folder
    }

    fun navigateUp() {
        if (_path.value.isNotEmpty()) _path.value = _path.value.dropLast(1)
    }

    /** Jumps to the folder at [index] in the breadcrumb (index -1 = root). */
    fun navigateToBreadcrumb(index: Int) {
        _path.value = if (index < 0) emptyList() else _path.value.take(index + 1)
    }

    // --- Folder CRUD ---

    fun createFolder(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            folderRepository.insertFolder(
                Folder(name = trimmed, parentFolderId = currentFolderId()),
            )
        }
    }

    fun renameFolder(folder: Folder, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { folderRepository.updateFolder(folder.copy(name = trimmed)) }
    }

    /** Deletes a folder (and its subfolders); the notes inside are moved back to the root. */
    fun deleteFolder(folder: Folder) {
        viewModelScope.launch { folderRepository.deleteFolder(folder) }
    }
}
