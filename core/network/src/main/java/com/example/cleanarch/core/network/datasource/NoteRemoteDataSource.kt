package com.example.cleanarch.core.network.datasource

import com.example.cleanarch.core.network.api.NoteApiService
import com.example.cleanarch.core.network.dto.NoteDto
import javax.inject.Inject

class NoteRemoteDataSource @Inject constructor(
    private val api: NoteApiService,
) {
    suspend fun getNotes(): Result<List<NoteDto>> = runCatching { api.getNotes() }

    suspend fun getNoteById(id: Long): Result<NoteDto> = runCatching { api.getNoteById(id) }

    suspend fun createNote(dto: NoteDto): Result<NoteDto> = runCatching { api.createNote(dto) }

    suspend fun updateNote(id: Long, dto: NoteDto): Result<NoteDto> =
        runCatching { api.updateNote(id, dto) }

    suspend fun deleteNote(id: Long): Result<Unit> = runCatching { api.deleteNote(id) }
}
