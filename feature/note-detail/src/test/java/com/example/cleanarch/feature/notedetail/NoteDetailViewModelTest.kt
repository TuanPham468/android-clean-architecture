package com.example.cleanarch.feature.notedetail

import androidx.lifecycle.SavedStateHandle
import com.example.cleanarch.domain.model.Note
import com.example.cleanarch.domain.usecase.GetNoteByIdUseCase
import com.example.cleanarch.domain.usecase.UpsertNoteUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NoteDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeNoteRepository

    private fun buildViewModel(noteId: Long = 0L): NoteDetailViewModel {
        return NoteDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NoteDetailNavArgs.NOTE_ID to noteId)),
            getNoteByIdUseCase = GetNoteByIdUseCase(repository),
            upsertNoteUseCase = UpsertNoteUseCase(repository),
        )
    }

    @Before
    fun setUp() {
        repository = FakeNoteRepository()
    }

    // --- New note (id = 0) ---

    @Test
    fun `new note starts with empty fields`() {
        val vm = buildViewModel(noteId = 0L)
        val state = vm.uiState.value
        assertEquals(0L, state.id)
        assertEquals("", state.title)
        assertEquals("", state.content)
        assertTrue(!state.isPinned)
    }

    // --- Existing note ---

    @Test
    fun `loads existing note into state`() = runTest {
        val note = Note(id = 1L, title = "Loaded", content = "Body", isPinned = true)
        repository.addNotes(note)

        val vm = buildViewModel(noteId = 1L)

        val state = vm.uiState.value
        assertEquals(1L, state.id)
        assertEquals("Loaded", state.title)
        assertEquals("Body", state.content)
        assertTrue(state.isPinned)
    }

    @Test
    fun `sets errorMessage when note id not found`() = runTest {
        val vm = buildViewModel(noteId = 99L)
        assertNotNull(vm.uiState.value.errorMessage)
    }

    // --- Field changes ---

    @Test
    fun `onTitleChange updates title in state`() {
        val vm = buildViewModel()
        vm.onTitleChange("New Title")
        assertEquals("New Title", vm.uiState.value.title)
    }

    @Test
    fun `onContentChange updates content in state`() {
        val vm = buildViewModel()
        vm.onContentChange("New content")
        assertEquals("New content", vm.uiState.value.content)
    }

    @Test
    fun `onPinToggle flips isPinned`() {
        val vm = buildViewModel()
        assertTrue(!vm.uiState.value.isPinned)

        vm.onPinToggle()
        assertTrue(vm.uiState.value.isPinned)

        vm.onPinToggle()
        assertTrue(!vm.uiState.value.isPinned)
    }

    // --- Save ---

    @Test
    fun `saveNote sets isSaved on success`() = runTest {
        val vm = buildViewModel()
        vm.onTitleChange("Valid Title")
        vm.onContentChange("Some content")

        vm.saveNote()

        assertTrue(vm.uiState.value.isSaved)
    }

    @Test
    fun `saveNote sets errorMessage when title is blank`() = runTest {
        val vm = buildViewModel()
        vm.onTitleChange("")

        vm.saveNote()

        assertNotNull(vm.uiState.value.errorMessage)
        assertTrue(!vm.uiState.value.isSaved)
    }

    @Test
    fun `saveNote sets errorMessage on repository failure`() = runTest {
        repository.shouldThrowOnUpsert = true
        val vm = buildViewModel()
        vm.onTitleChange("Valid Title")

        vm.saveNote()

        assertNotNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun `clearError nullifies errorMessage`() = runTest {
        val vm = buildViewModel(noteId = 99L) // triggers "not found" error
        assertNotNull(vm.uiState.value.errorMessage)

        vm.clearError()

        assertNull(vm.uiState.value.errorMessage)
    }
}
