package com.example.cleanarch.feature.notes

import app.cash.turbine.test
import com.example.cleanarch.domain.model.Note
import com.example.cleanarch.domain.usecase.DeleteNoteUseCase
import com.example.cleanarch.domain.usecase.GetNotesUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NotesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeNoteRepository
    private lateinit var viewModel: NotesViewModel

    @Before
    fun setUp() {
        repository = FakeNoteRepository()
        viewModel = NotesViewModel(
            getNotesUseCase = GetNotesUseCase(repository),
            deleteNoteUseCase = DeleteNoteUseCase(repository),
        )
    }

    @Test
    fun `initial state has empty notes list`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.notes.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState reflects notes from repository`() = runTest {
        val notes = listOf(
            Note(id = 1, title = "First", content = ""),
            Note(id = 2, title = "Second", content = ""),
        )

        viewModel.uiState.test {
            awaitItem() // initial empty

            repository.addNotes(*notes.toTypedArray())
            assertEquals(notes, awaitItem().notes)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteNote removes note from repository`() = runTest {
        val note = Note(id = 1, title = "Delete me", content = "")
        repository.addNotes(note)

        viewModel.uiState.test {
            awaitItem() // initial empty
            awaitItem() // after addNotes

            viewModel.deleteNote(note)
            assertTrue(awaitItem().notes.isEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState has no error initially`() = runTest {
        viewModel.uiState.test {
            assertNull(awaitItem().errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
