package com.example.cleanarch.feature.notedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cleanarch.domain.model.Note
import com.example.cleanarch.domain.usecase.GetNoteByIdUseCase
import com.example.cleanarch.domain.usecase.UpsertNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val upsertNoteUseCase: UpsertNoteUseCase,
) : ViewModel() {

    private val noteId: Long = checkNotNull(savedStateHandle[NoteDetailNavArgs.NOTE_ID])

    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState = _uiState.asStateFlow()

    init {
        if (noteId != 0L) loadNote(noteId)
    }

    private fun loadNote(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val note = getNoteByIdUseCase(id)
            _uiState.update { state ->
                if (note != null) {
                    state.copy(
                        id = note.id,
                        title = note.title,
                        content = note.content,
                        isPinned = note.isPinned,
                        isLoading = false,
                    )
                } else {
                    state.copy(isLoading = false, errorMessage = "Note not found")
                }
            }
        }
    }

    fun onTitleChange(title: String) = _uiState.update { it.copy(title = title) }

    fun onContentChange(content: String) = _uiState.update { it.copy(content = content) }

    fun onPinToggle() = _uiState.update { it.copy(isPinned = !it.isPinned) }

    fun saveNote() {
        viewModelScope.launch {
            val state = _uiState.value
            runCatching {
                upsertNoteUseCase(
                    Note(
                        id = state.id,
                        title = state.title,
                        content = state.content,
                        isPinned = state.isPinned,
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaved = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}
