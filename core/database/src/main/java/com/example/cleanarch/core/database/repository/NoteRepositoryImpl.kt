package com.example.cleanarch.core.database.repository

import com.example.cleanarch.core.database.dao.NoteDao
import com.example.cleanarch.core.database.mapper.toDomain
import com.example.cleanarch.core.database.mapper.toEntity
import com.example.cleanarch.core.network.datasource.NoteRemoteDataSource
import com.example.cleanarch.core.network.mapper.toDomain
import com.example.cleanarch.core.network.mapper.toDto
import com.example.cleanarch.domain.model.Note
import com.example.cleanarch.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Offline-first implementation:
 * - Room is the single source of truth; the UI always observes local data.
 * - Writes are persisted locally first, then synced to the remote best-effort.
 * - Call [refresh] to pull the latest notes from the remote and cache them locally.
 */
class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao,
    private val remote: NoteRemoteDataSource,
) : NoteRepository {

    override fun getNotes(): Flow<List<Note>> =
        dao.getNotes().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getNoteById(id: Long): Note? =
        dao.getNoteById(id)?.toDomain()

    override suspend fun upsertNote(note: Note) {
        dao.upsertNote(note.toEntity())
        if (note.id == 0L) {
            remote.createNote(note.toDto())
        } else {
            remote.updateNote(note.id, note.toDto())
        }
        // Remote failures are intentionally swallowed — local write already succeeded.
    }

    override suspend fun deleteNote(note: Note) {
        dao.deleteNote(note.toEntity())
        remote.deleteNote(note.id)
    }

    /** Fetches notes from the remote and replaces the local cache. */
    suspend fun refresh() {
        remote.getNotes()
            .onSuccess { dtos ->
                dtos.map { it.toDomain().toEntity() }
                    .forEach { dao.upsertNote(it) }
            }
    }
}
