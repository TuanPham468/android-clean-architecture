package com.example.cleanarch.feature.notes

import com.example.cleanarch.domain.model.Note

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
