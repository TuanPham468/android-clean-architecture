package com.example.cleanarch.domain.repository

import com.example.cleanarch.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    suspend fun upsertNote(note: Note)
    suspend fun deleteNote(note: Note)
}
