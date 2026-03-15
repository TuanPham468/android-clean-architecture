package com.example.cleanarch.domain.usecase

import app.cash.turbine.test
import com.example.cleanarch.domain.FakeNoteRepository
import com.example.cleanarch.domain.model.Note
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetNotesUseCaseTest {

    private lateinit var repository: FakeNoteRepository
    private lateinit var useCase: GetNotesUseCase

    @Before
    fun setUp() {
        repository = FakeNoteRepository()
        useCase = GetNotesUseCase(repository)
    }

    @Test
    fun `returns empty list when repository has no notes`() = runTest {
        useCase().test {
            assertEquals(emptyList<Note>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `returns notes emitted by repository`() = runTest {
        val notes = listOf(
            Note(id = 1, title = "First", content = "Content 1"),
            Note(id = 2, title = "Second", content = "Content 2"),
        )
        repository.addNotes(*notes.toTypedArray())

        useCase().test {
            assertEquals(notes, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits updated list when repository changes`() = runTest {
        val note = Note(id = 1, title = "Hello", content = "World")

        useCase().test {
            assertEquals(emptyList<Note>(), awaitItem())

            repository.addNotes(note)
            assertEquals(listOf(note), awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
