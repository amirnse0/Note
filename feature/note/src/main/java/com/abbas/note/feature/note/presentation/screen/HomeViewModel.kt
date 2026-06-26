package com.abbas.note.feature.note.presentation.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abbas.note.core.domain.usecase.GetAllNotesUseCase
import com.abbas.note.core.domain.usecase.GetAllLabelsUseCase
import com.abbas.note.core.domain.usecase.AddLabelUseCase
import com.abbas.note.core.domain.usecase.UpdateLabelUseCase
import com.abbas.note.core.domain.usecase.DeleteLabelUseCase
import com.abbas.note.core.domain.usecase.GetAllNoteLabelCrossRefsUseCase
import com.abbas.note.core.domain.usecase.DeleteNoteUseCase
import com.abbas.note.core.domain.usecase.SearchNotesUseCase
import com.abbas.note.core.model.Note
import com.abbas.note.core.model.Label
import com.abbas.note.core.model.NoteStatus
import com.abbas.note.feature.note.item.NoteItem
import com.abbas.note.feature.note.item.asUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getAllNotesUseCase: GetAllNotesUseCase,
    getAllLabelsUseCase: GetAllLabelsUseCase,
    private val addLabelUseCase: AddLabelUseCase,
    private val updateLabelUseCase: UpdateLabelUseCase,
    private val deleteLabelUseCase: DeleteLabelUseCase,
    getAllNoteLabelCrossRefsUseCase: GetAllNoteLabelCrossRefsUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val searchNotesUseCase: SearchNotesUseCase
) : ViewModel() {

    val notes: StateFlow<List<Note>> = getAllNotesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val labels: StateFlow<List<Label>> = getAllLabelsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val noteLabelCrossRefs: StateFlow<List<Pair<Long, Long>>> = getAllNoteLabelCrossRefsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Search ---

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<NoteItem>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                searchNotesUseCase(query).map { notes ->
                    notes
                        .filter { it.status == NoteStatus.NORMAL }
                        .map { it.asUiModel() }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    // --- Labels ---

    fun createLabel(name: String) {
        viewModelScope.launch {
            addLabelUseCase(Label(name = name))
        }
    }

    fun updateLabel(label: Label) {
        viewModelScope.launch {
            updateLabelUseCase(label)
        }
    }

    fun deleteLabel(label: Label) {
        viewModelScope.launch {
            deleteLabelUseCase(label)
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            deleteNoteUseCase(note)
        }
    }
}
