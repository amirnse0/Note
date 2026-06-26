package com.abbas.note.feature.note.presentation.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abbas.note.core.domain.usecase.EmptyTrashUseCase
import com.abbas.note.core.domain.usecase.DeleteForEverNoteUseCase
import com.abbas.note.core.domain.usecase.RetrieveNoteUseCase
import com.abbas.note.core.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrashViewModel @Inject constructor(
    private val emptyTrashUseCase: EmptyTrashUseCase,
    private val deleteForEverNoteUseCase: DeleteForEverNoteUseCase,
    private val retrieveNoteUseCase: RetrieveNoteUseCase
) : ViewModel() {

    fun emptyTrash() {
        viewModelScope.launch {
            emptyTrashUseCase()
        }
    }

    fun deleteNoteForever(note: Note) {
        viewModelScope.launch {
            deleteForEverNoteUseCase(note)
        }
    }

    fun retrieveNote(note: Note) {
        viewModelScope.launch {
            retrieveNoteUseCase(note)
        }
    }
}
