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
import com.abbas.note.core.model.Note
import com.abbas.note.core.model.Label
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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
    private val deleteNoteUseCase: DeleteNoteUseCase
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
