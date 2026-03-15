package com.example.cleanarch.domain.usecase

import app.cash.turbine.test
import com.example.cleanarch.domain.FakeNoteRepository
import com.example.cleanarch.domain.model.Note
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DeleteNoteUseCaseTest {

    private lateinit var repository: FakeNoteRepository
    private lateinit var useCase: DeleteNoteUseCase

    @Before
    fun setUp() {
        repository = FakeNoteRepository()
        useCase = DeleteNoteUseCase(repository)
    }

    @Test
    fun `removes note from repository`() = runTest {
        val note = Note(id = 1, title = "To delete", content = "")
        repository.addNotes(note)

        useCase(note)

        repository.getNotes().test {
            assertEquals(emptyList<Note>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `only removes the targeted note`() = runTest {
        val noteA = Note(id = 1, title = "Keep", content = "")
        val noteB = Note(id = 2, title = "Delete me", content = "")
        repository.addNotes(noteA, noteB)

        useCase(noteB)

        repository.getNotes().test {
            val remaining = awaitItem()
            assertEquals(1, remaining.size)
            assertEquals(noteA, remaining[0])
            cancelAndIgnoreRemainingEvents()
        }
    }
}
