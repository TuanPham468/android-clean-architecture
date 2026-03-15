package com.example.cleanarch.domain.usecase

import com.example.cleanarch.domain.model.Note
import com.example.cleanarch.domain.repository.NoteRepository
import javax.inject.Inject

class GetNoteByIdUseCase @Inject constructor(
    private val repository: NoteRepository,
) {
    suspend operator fun invoke(id: Long): Note? = repository.getNoteById(id)
}
