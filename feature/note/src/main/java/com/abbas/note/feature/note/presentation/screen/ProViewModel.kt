package com.abbas.note.feature.note.presentation.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abbas.core.data.reopsitory.ProRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class ProViewModel @Inject constructor(
    proRepository: ProRepository,
) : ViewModel() {

    val isPro: StateFlow<Boolean> = proRepository.isPro
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            // Seed synchronously so a Pro user is never briefly blocked on the first frame.
            initialValue = runBlocking { proRepository.isPro.first() },
        )
}
