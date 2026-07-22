package com.abbas.note.feature.note.presentation.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abbas.note.core.domain.usecase.AddNoteUseCase
import com.abbas.note.core.domain.usecase.AddLabelUseCase
import com.abbas.note.core.domain.usecase.GetAllLabelsUseCase
import com.abbas.note.core.domain.usecase.GetSingleNoteUseCase
import com.abbas.note.core.domain.usecase.UpdateNoteUseCase
import com.abbas.note.core.domain.usecase.GetAllNoteLabelCrossRefsUseCase
import com.abbas.note.core.domain.usecase.DeleteNoteUseCase
import com.abbas.note.core.domain.usecase.ArchiveNoteUseCase
import com.abbas.note.core.domain.usecase.UnarchiveNoteUseCase
import com.abbas.note.core.model.Note
import com.abbas.note.core.model.Label
import com.abbas.note.core.model.NoteStatus
import com.abbas.note.core.model.ChecklistItem
import com.abbas.note.core.model.Photo
import com.abbas.note.core.model.Voice
import com.mohamedrejeb.richeditor.model.RichTextState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import com.abbas.note.core.common.di.ApplicationScope
import javax.inject.Inject

/** Maximum number of characters allowed in a picture's subtitle. */
const val MAX_SUBTITLE_LENGTH = 35

data class AddNoteUiState(
    val title: String = "",
    val content: String = "",
    val color: Int = 0xFFFFFFFF.toInt(),
    val selectedLabels: List<Label> = emptyList(),
    val isPinned: Boolean = false,
    val hasCheckboxes: Boolean = false,
    val checklist: List<ChecklistItem> = emptyList(),
    val photos: List<Photo> = emptyList(),
    val voices: List<Voice> = emptyList(),
    val status: NoteStatus = NoteStatus.NORMAL,
    val folderId: Long = com.abbas.note.core.model.ROOT_FOLDER_ID
)

enum class SaveResult {
    SAVED,
    UNCHANGED,
    EMPTY
}

@HiltViewModel
class AddNoteViewModel @Inject constructor(
    private val addNoteUseCase: AddNoteUseCase,
    private val addLabelUseCase: AddLabelUseCase,
    private val getAllLabelsUseCase: GetAllLabelsUseCase,
    private val getSingleNoteUseCase: GetSingleNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val getAllNoteLabelCrossRefsUseCase: GetAllNoteLabelCrossRefsUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val archiveNoteUseCase: ArchiveNoteUseCase,
    private val unarchiveNoteUseCase: UnarchiveNoteUseCase,
    @ApplicationScope private val externalScope: CoroutineScope
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddNoteUiState())
    val uiState: StateFlow<AddNoteUiState> = _uiState.asStateFlow()

    val richTextState = RichTextState()

    val allLabels: StateFlow<List<Label>> = getAllLabelsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var isSaved = false
    private var editingNoteId: Long? = null
    private var editingNoteCreatedAt: Long = 0
    private var editingNoteStatus: NoteStatus = NoteStatus.NORMAL
    private var editingNoteIsPinned: Boolean = false
    private var initialNoteState: AddNoteUiState? = null

    fun initialize(noteId: Long?) {
        if (noteId == null || editingNoteId == noteId) return
        editingNoteId = noteId
        viewModelScope.launch {
            try {
                val note = getSingleNoteUseCase(noteId.toInt())
                editingNoteCreatedAt = note.createdAt
                editingNoteStatus = note.status
                editingNoteIsPinned = note.isPinned
                val loadedState = AddNoteUiState(
                    title = note.title,
                    content = note.content,
                    color = note.color,
                    isPinned = note.isPinned,
                    hasCheckboxes = note.hasCheckboxes,
                    checklist = note.checklist,
                    photos = note.photos,
                    voices = note.voices,
                    status = note.status,
                    folderId = note.folderId
                )
                _uiState.update {
                    it.copy(
                        title = note.title,
                        content = note.content,
                        color = note.color,
                        isPinned = note.isPinned,
                        hasCheckboxes = note.hasCheckboxes,
                        checklist = note.checklist,
                        photos = note.photos,
                        voices = note.voices,
                        status = note.status,
                        folderId = note.folderId
                    )
                }
                richTextState.setHtml(note.content)

                // Load selected labels
                val refs = getAllNoteLabelCrossRefsUseCase().first()
                val ourLabelIds = refs.filter { it.first == noteId }.map { it.second }.toSet()
                if (ourLabelIds.isEmpty()) {
                    _uiState.update { it.copy(selectedLabels = emptyList()) }
                    initialNoteState = loadedState.copy(selectedLabels = emptyList())
                } else {
                    val labels = getAllLabelsUseCase().first()
                    val selected = labels.filter { it.id in ourLabelIds }
                    _uiState.update { it.copy(selectedLabels = selected) }
                    initialNoteState = loadedState.copy(selectedLabels = selected)
                }
            } catch (e: Exception) {
                // Note not found or other load error
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
        isSaved = false
    }

    /** Sets the folder this note belongs to (used when creating a note in a folder, or moving it). */
    fun setNoteFolder(folderId: Long) {
        _uiState.update { it.copy(folderId = folderId) }
        isSaved = false
    }

    /** Updates the subtitle of a single picture (identified by its file path). */
    fun updatePhotoSubtitle(path: String, subtitle: String) {
        _uiState.update { state ->
            state.copy(
                photos = state.photos.map {
                    if (it.path == path) it.copy(subtitle = subtitle.take(MAX_SUBTITLE_LENGTH)) else it
                }
            )
        }
        isSaved = false
    }

    fun updateVoiceCaption(path: String, caption: String) {
        _uiState.update { state ->
            state.copy(
                voices = state.voices.map { if (it.path == path) it.copy(caption = caption) else it }
            )
        }
        isSaved = false
    }

    fun togglePin() {
        _uiState.update { it.copy(isPinned = !it.isPinned) }
        isSaved = false
    }

    fun updateContent(content: String) {
        _uiState.update { it.copy(content = content) }
        isSaved = false
    }

    fun toggleCheckboxes(rawText: String = "") {
        _uiState.update { state ->
            val newHasCheckboxes = !state.hasCheckboxes
            if (newHasCheckboxes) {
                val textToSplit = (if (rawText.isNotEmpty()) rawText else state.content)
                    .replace("<br>", "\n")
                    .replace("<p>", "")
                    .replace("</p>", "\n")
                    .trim()
                val newChecklist = if (textToSplit.isBlank()) {
                    listOf(ChecklistItem("", false))
                } else {
                    textToSplit.split("\n").map { line ->
                        val trimmed = line.trimStart()
                        val isChecked = trimmed.startsWith("- [x]")
                        val text = trimmed.removePrefix("- [x] ").removePrefix("- [ ] ")
                        ChecklistItem(text = text, isChecked = isChecked)
                    }
                }
                state.copy(hasCheckboxes = true, checklist = newChecklist, content = "")
            } else {
                // Convert checklist to text and prepend to existing content
                val convertedChecklistHtml = state.checklist.joinToString("") { "<p>${it.text}</p>" }
                val combinedContent = if (state.content.isNotBlank()) {
                    if (convertedChecklistHtml.isNotBlank()) "$convertedChecklistHtml${state.content}" else state.content
                } else {
                    convertedChecklistHtml
                }
                state.copy(hasCheckboxes = false, content = combinedContent, checklist = emptyList())
            }
        }
        isSaved = false
    }

    fun updateChecklistItem(index: Int, text: String, isChecked: Boolean) {
        _uiState.update { state ->
            val newList = state.checklist.toMutableList()
            if (index in newList.indices) {
                newList[index] = ChecklistItem(text, isChecked)
            }
            state.copy(checklist = newList)
        }
        isSaved = false
    }

    fun addChecklistItem() {
        _uiState.update { state ->
            val newList = state.checklist + ChecklistItem("", false)
            state.copy(checklist = newList)
        }
        isSaved = false
    }

    fun removeChecklistItem(index: Int) {
        _uiState.update { state ->
            val newList = state.checklist.toMutableList()
            if (index in newList.indices) {
                newList.removeAt(index)
            }
            state.copy(checklist = newList)
        }
        isSaved = false
    }

    fun updateColor(color: Int) {
        _uiState.update { it.copy(color = color) }
        isSaved = false
    }

    fun selectLabel(label: Label) {
        _uiState.update { state ->
            val updated = if (state.selectedLabels.contains(label)) {
                state.selectedLabels - label
            } else {
                state.selectedLabels + label
            }
            state.copy(selectedLabels = updated)
        }
        isSaved = false
    }

    fun preSelectLabelByName(name: String) {
        viewModelScope.launch {
            val labels = getAllLabelsUseCase().first()
            val label = labels.find { it.name.equals(name, ignoreCase = true) }
            if (label != null && !_uiState.value.selectedLabels.contains(label)) {
                _uiState.update { state -> state.copy(selectedLabels = state.selectedLabels + label) }
                isSaved = false
            }
        }
    }
    fun addPhotoFromUri(uri: android.net.Uri, context: android.content.Context) {
        viewModelScope.launch {
            try {
                val file = java.io.File(context.filesDir, "photo_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                addPhoto(file.absolutePath)
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun createAndSelectLabel(name: String) {
        viewModelScope.launch {
            val label = Label(name = name)
            val newId = addLabelUseCase(label)
            val newLabel = Label(id = newId, name = name)
            _uiState.update { state ->
                state.copy(selectedLabels = state.selectedLabels + newLabel)
            }
            isSaved = false
        }
    }

    fun reset() {
        _uiState.value = AddNoteUiState()
        richTextState.clear()
        isSaved = false
        editingNoteId = null
        editingNoteCreatedAt = 0
        editingNoteStatus = NoteStatus.NORMAL
        editingNoteIsPinned = false
        initialNoteState = null
    }

    private fun AddNoteUiState.hasActualContent(): Boolean {
        return title.isNotBlank() ||
               content.isNotBlank() ||
               photos.isNotEmpty() ||
               voices.isNotEmpty() ||
               (hasCheckboxes && checklist.any { it.text.isNotBlank() })
    }

    fun saveNote(): SaveResult {
        if (isSaved) return SaveResult.UNCHANGED
        val currentState = _uiState.value
        
        // Check if the note is being edited and hasn't changed
        if (editingNoteId != null && currentState == initialNoteState) {
            isSaved = true
            return SaveResult.UNCHANGED
        }

        // Only save if there's actually some content or title
        if (currentState.hasActualContent()) {
            externalScope.launch {
                try {
                    if (editingNoteId != null) {
                        val note = Note(
                            id = editingNoteId!!,
                            title = currentState.title,
                            content = currentState.content,
                            createdAt = editingNoteCreatedAt,
                            updatedAt = System.currentTimeMillis(),
                            color = currentState.color,
                            isPinned = currentState.isPinned,
                            hasCheckboxes = currentState.hasCheckboxes,
                            checklist = currentState.checklist,
                            photos = currentState.photos,
                            voices = currentState.voices,
                            folderId = currentState.folderId,
                            status = editingNoteStatus
                        )
                        updateNoteUseCase(note, currentState.selectedLabels.map { it.id.toInt() })
                        initialNoteState = currentState.copy(status = editingNoteStatus)
                    } else {
                        val note = Note(
                            id = 0, // Auto-generated by Room
                            title = currentState.title,
                            content = currentState.content,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis(),
                            color = currentState.color,
                            isPinned = currentState.isPinned,
                            hasCheckboxes = currentState.hasCheckboxes,
                            checklist = currentState.checklist,
                            photos = currentState.photos,
                            voices = currentState.voices,
                            folderId = currentState.folderId,
                            status = NoteStatus.NORMAL
                        )
                        val noteId = addNoteUseCase(note, currentState.selectedLabels.map { it.id.toInt() })
                        editingNoteId = noteId
                        editingNoteStatus = NoteStatus.NORMAL
                        editingNoteCreatedAt = note.createdAt
                        initialNoteState = currentState.copy(status = NoteStatus.NORMAL)
                    }
                } catch (e: Exception) {
                    // Handle validation exception if necessary
                }
            }
            isSaved = true
            return SaveResult.SAVED
        }
        return SaveResult.EMPTY
    }

    fun deleteNote(): Boolean {
        val noteId = editingNoteId
        if (noteId == null) {
            isSaved = true
            return false
        }
        externalScope.launch {
            try {
                val note = getSingleNoteUseCase(noteId.toInt())
                deleteNoteUseCase(note)
            } catch (e: Exception) {
                // Handle error
            }
        }
        isSaved = true
        return true
    }

    fun makeCopy(): Boolean {
        val currentState = _uiState.value
        if (!currentState.hasActualContent()) return false
        
        externalScope.launch {
            try {
                val note = Note(
                    id = 0,
                    title = currentState.title,
                    content = currentState.content,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    color = currentState.color,
                    isPinned = currentState.isPinned,
                    hasCheckboxes = currentState.hasCheckboxes,
                    checklist = currentState.checklist,
                    photos = currentState.photos,
                    voices = currentState.voices,
                    folderId = currentState.folderId,
                    status = currentState.status
                )
                addNoteUseCase(note, currentState.selectedLabels.map { it.id.toInt() })
            } catch (e: Exception) {
                // Handle error
            }
        }
        return true
    }

    fun archiveNote(): Boolean {
        val currentState = _uiState.value
        val noteId = editingNoteId
        if (noteId == null) {
            if (currentState.hasActualContent()) {
                externalScope.launch {
                    try {
                        val note = Note(
                            id = 0,
                            title = currentState.title,
                            content = currentState.content,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis(),
                            color = currentState.color,
                            isPinned = currentState.isPinned,
                            hasCheckboxes = currentState.hasCheckboxes,
                            checklist = currentState.checklist,
                            photos = currentState.photos,
                            voices = currentState.voices,
                            folderId = currentState.folderId,
                            status = NoteStatus.ARCHIVED
                        )
                        addNoteUseCase(note, currentState.selectedLabels.map { it.id.toInt() })
                    } catch (e: Exception) {
                        // Handle error
                    }
                }
                // Update UI state for new archived note
                _uiState.update { it.copy(status = NoteStatus.ARCHIVED) }
                isSaved = true
                return true
            }
            isSaved = true
            return false
        } else {
            externalScope.launch {
                try {
                    val note = getSingleNoteUseCase(noteId.toInt())
                    archiveNoteUseCase(note)
                } catch (e: Exception) {
                    // Handle error
                }
            }
            // Update UI state and editing status for existing note
            editingNoteStatus = NoteStatus.ARCHIVED
            _uiState.update { it.copy(status = NoteStatus.ARCHIVED) }
            isSaved = true
            return true
        }
    }

    fun unarchiveNote(): Boolean {
        val noteId = editingNoteId ?: return false
        externalScope.launch {
            try {
                val note = getSingleNoteUseCase(noteId.toInt())
                unarchiveNoteUseCase(note)
            } catch (e: Exception) {
                // Handle error
            }
        }
        // Update UI state and editing status for unarchived note
        editingNoteStatus = NoteStatus.NORMAL
        _uiState.update { it.copy(status = NoteStatus.NORMAL) }
        isSaved = true
        return true
    }

    fun addPhoto(path: String) {
        _uiState.update { state ->
            val updatedPhotos = state.photos + Photo(path = path)
            state.copy(photos = updatedPhotos)
        }
        isSaved = false
    }

    /** Removes a picture (and with it, its subtitle). Matched by path so an edited subtitle
     *  can't leave a stale reference behind. */
    fun removePhoto(photo: Photo) {
        _uiState.update { state ->
            state.copy(photos = state.photos.filterNot { it.path == photo.path })
        }
        isSaved = false
    }

    fun addVoice(path: String, name: String) {
        _uiState.update { state ->
            val updatedVoices = state.voices + Voice(path = path, name = name)
            state.copy(voices = updatedVoices)
        }
        isSaved = false
    }

    /** Removes a voice memo (and with it, its caption). Matched by path for the same reason. */
    fun removeVoice(voice: Voice) {
        _uiState.update { state ->
            state.copy(voices = state.voices.filterNot { it.path == voice.path })
        }
        isSaved = false
    }
}
