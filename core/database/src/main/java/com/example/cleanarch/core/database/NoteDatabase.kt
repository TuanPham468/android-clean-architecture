package com.example.cleanarch.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.cleanarch.core.database.dao.NoteDao
import com.example.cleanarch.core.database.entity.NoteEntity

@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        const val DATABASE_NAME = "notes.db"
    }
}
