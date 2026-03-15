package com.example.cleanarch.domain.usecase

import app.cash.turbine.test
import com.example.cleanarch.domain.FakeNoteRepository
import com.example.cleanarch.domain.model.Note
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class UpsertNoteUseCaseTest {

    private lateinit var repository: FakeNoteRepository
    private lateinit var useCase: UpsertNoteUseCase

    @Before
    fun setUp() {
        repository = FakeNoteRepository()
        useCase = UpsertNoteUseCase(repository)
    }

    @Test
    fun `saves note when title is valid`() = runTest {
        val note = Note(id = 0, title = "My Note", content = "Some content")

        useCase(note)

        repository.getNotes().test {
            val saved = awaitItem()
            assertEquals(1, saved.size)
            assertEquals("My Note", saved[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `throws when title is blank`() = runTest {
        useCase(Note(title = "", content = "content"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `throws when title is whitespace only`() = runTest {
        useCase(Note(title = "   ", content = "content"))
    }

    @Test
    fun `updates existing note when id matches`() = runTest {
        val original = Note(id = 1, title = "Original", content = "Old content")
        repository.addNotes(original)

        val updated = original.copy(title = "Updated", content = "New content")
        useCase(updated)

        repository.getNotes().test {
            val notes = awaitItem()
            assertEquals(1, notes.size)
            assertEquals("Updated", notes[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
