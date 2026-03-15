package com.example.cleanarch.feature.notedetail

import com.example.cleanarch.domain.model.Note
import com.example.cleanarch.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNoteRepository : NoteRepository {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())

    var shouldThrowOnUpsert = false

    override fun getNotes(): Flow<List<Note>> = _notes

    override suspend fun getNoteById(id: Long): Note? =
        _notes.value.find { it.id == id }

    override suspend fun upsertNote(note: Note) {
        if (shouldThrowOnUpsert) error("Simulated DB error")
        val current = _notes.value.toMutableList()
        val index = current.indexOfFirst { it.id == note.id }
        if (index >= 0) current[index] = note
        else current.add(note.copy(id = (current.maxOfOrNull { it.id } ?: 0L) + 1L))
        _notes.value = current
    }

    override suspend fun deleteNote(note: Note) {
        _notes.value = _notes.value.filter { it.id != note.id }
    }

    fun addNotes(vararg notes: Note) {
        _notes.value = _notes.value + notes.toList()
    }
}
