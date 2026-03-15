package com.example.cleanarch.domain.usecase

import com.example.cleanarch.domain.FakeNoteRepository
import com.example.cleanarch.domain.model.Note
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetNoteByIdUseCaseTest {

    private lateinit var repository: FakeNoteRepository
    private lateinit var useCase: GetNoteByIdUseCase

    @Before
    fun setUp() {
        repository = FakeNoteRepository()
        useCase = GetNoteByIdUseCase(repository)
    }

    @Test
    fun `returns note when it exists`() = runTest {
        val note = Note(id = 1, title = "Title", content = "Content")
        repository.addNotes(note)

        assertEquals(note, useCase(1L))
    }

    @Test
    fun `returns null when note does not exist`() = runTest {
        assertNull(useCase(99L))
    }
}
