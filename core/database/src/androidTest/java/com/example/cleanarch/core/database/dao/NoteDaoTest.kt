package com.example.cleanarch.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.example.cleanarch.core.database.NoteDatabase
import com.example.cleanarch.core.database.entity.NoteEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoteDaoTest {

    private lateinit var db: NoteDatabase
    private lateinit var dao: NoteDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NoteDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = db.noteDao()
    }

    @After
    fun tearDown() = db.close()

    // --- Insert / Upsert ---

    @Test
    fun insertNoteAndRetrieveById() = runTest {
        val entity = NoteEntity(id = 0, title = "Hello", content = "World", timestamp = 1000L, isPinned = false)
        dao.upsertNote(entity)

        dao.getNotes().test {
            val notes = awaitItem()
            assertEquals(1, notes.size)
            assertEquals("Hello", notes[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun upsertUpdatesExistingNote() = runTest {
        val entity = NoteEntity(id = 1, title = "Original", content = "Old", timestamp = 1000L, isPinned = false)
        dao.upsertNote(entity)

        val updated = entity.copy(title = "Updated", content = "New")
        dao.upsertNote(updated)

        dao.getNotes().test {
            val notes = awaitItem()
            assertEquals(1, notes.size)
            assertEquals("Updated", notes[0].title)
            assertEquals("New", notes[0].content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // --- Query by id ---

    @Test
    fun getNoteByIdReturnsCorrectNote() = runTest {
        val entity = NoteEntity(id = 1, title = "Find me", content = "", timestamp = 1000L, isPinned = false)
        dao.upsertNote(entity)

        val result = dao.getNoteById(1L)
        assertEquals("Find me", result?.title)
    }

    @Test
    fun getNoteByIdReturnsNullWhenNotFound() = runTest {
        assertNull(dao.getNoteById(999L))
    }

    // --- Delete ---

    @Test
    fun deleteNoteRemovesItFromDatabase() = runTest {
        val entity = NoteEntity(id = 1, title = "Delete me", content = "", timestamp = 1000L, isPinned = false)
        dao.upsertNote(entity)
        dao.deleteNote(entity)

        dao.getNotes().test {
            assertEquals(emptyList<NoteEntity>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteOnlyRemovesTargetNote() = runTest {
        val noteA = NoteEntity(id = 1, title = "Keep", content = "", timestamp = 1000L, isPinned = false)
        val noteB = NoteEntity(id = 2, title = "Remove", content = "", timestamp = 2000L, isPinned = false)
        dao.upsertNote(noteA)
        dao.upsertNote(noteB)

        dao.deleteNote(noteB)

        dao.getNotes().test {
            val notes = awaitItem()
            assertEquals(1, notes.size)
            assertEquals("Keep", notes[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // --- Ordering ---

    @Test
    fun getNotesOrdersPinnedNotesFirst() = runTest {
        val unpinned = NoteEntity(id = 1, title = "Unpinned", content = "", timestamp = 1000L, isPinned = false)
        val pinned = NoteEntity(id = 2, title = "Pinned", content = "", timestamp = 500L, isPinned = true)
        dao.upsertNote(unpinned)
        dao.upsertNote(pinned)

        dao.getNotes().test {
            val notes = awaitItem()
            assertEquals("Pinned", notes[0].title)
            assertEquals("Unpinned", notes[1].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun getNotesOrdersByTimestampDescWithinSamePinGroup() = runTest {
        val older = NoteEntity(id = 1, title = "Older", content = "", timestamp = 1000L, isPinned = false)
        val newer = NoteEntity(id = 2, title = "Newer", content = "", timestamp = 2000L, isPinned = false)
        dao.upsertNote(older)
        dao.upsertNote(newer)

        dao.getNotes().test {
            val notes = awaitItem()
            assertEquals("Newer", notes[0].title)
            assertEquals("Older", notes[1].title)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
