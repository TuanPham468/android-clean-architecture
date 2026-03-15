package com.example.cleanarch.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cleanarch.domain.model.Note
import com.example.cleanarch.domain.usecase.DeleteNoteUseCase
import com.example.cleanarch.domain.usecase.GetNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val getNotesUseCase: GetNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
) : ViewModel() {

    private val _error = MutableStateFlow<String?>(null)

    val uiState = getNotesUseCase()
        .catch { e -> _error.update { e.message } }
        .map { notes -> NotesUiState(notes = notes) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotesUiState(isLoading = true),
        )

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            runCatching { deleteNoteUseCase(note) }
                .onFailure { e -> _error.update { e.message } }
        }
    }

    fun clearError() = _error.update { null }
}
