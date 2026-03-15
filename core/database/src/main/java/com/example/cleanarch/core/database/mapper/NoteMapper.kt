package com.example.cleanarch.core.database.mapper

import com.example.cleanarch.core.database.entity.NoteEntity
import com.example.cleanarch.domain.model.Note

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    title = title,
    content = content,
    timestamp = timestamp,
    isPinned = isPinned,
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    content = content,
    timestamp = timestamp,
    isPinned = isPinned,
)
