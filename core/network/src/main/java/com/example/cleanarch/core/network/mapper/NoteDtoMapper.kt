package com.example.cleanarch.core.network.mapper

import com.example.cleanarch.core.network.dto.NoteDto
import com.example.cleanarch.domain.model.Note

fun NoteDto.toDomain(): Note = Note(
    id = id,
    title = title,
    content = content,
    timestamp = timestamp,
    isPinned = isPinned,
)

fun Note.toDto(): NoteDto = NoteDto(
    id = id,
    title = title,
    content = content,
    timestamp = timestamp,
    isPinned = isPinned,
)
