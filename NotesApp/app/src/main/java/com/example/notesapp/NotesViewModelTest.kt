package com.example.notesapp

import com.example.notesapp.data.model.Note
import com.example.notesapp.domain.usecase.AddNoteUseCase
import com.example.notesapp.domain.usecase.DeleteNoteUseCase
import com.example.notesapp.domain.usecase.GetAllNotesUseCase
import com.example.notesapp.ui.screens.NotesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NotesViewModelTest {

    @Mock
    private lateinit var getAllNotesUseCase: GetAllNotesUseCase

    @Mock
    private lateinit var addNoteUseCase: AddNoteUseCase

    @Mock
    private lateinit var deleteNoteUseCase: DeleteNoteUseCase

    private lateinit var viewModel: NotesViewModel

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val testNotes = listOf(
            Note(id = 1, title = "Test 1", content = "Content 1"),
            Note(id = 2, title = "Test 2", content = "Content 2")
        )

        `when`(getAllNotesUseCase.invoke()).thenReturn(flowOf(testNotes))

        viewModel = NotesViewModel(
            getAllNotesUseCase = getAllNotesUseCase,
            addNoteUseCase = addNoteUseCase,
            deleteNoteUseCase = deleteNoteUseCase,
            ioDispatcher = testDispatcher,
            mainDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testLoadNotes() = runTest {
        // When
        viewModel.loadNotes()

        // Then
        assertEquals(2, viewModel.notes.value.size)
        assertEquals("Test 1", viewModel.notes.value[0].title)
    }

    @Test
    fun testInsertNote() = runTest {
        // Given
        val title = "New Note"
        val content = "New Content"
        val expectedNote = Note(title = title, content = content)

        `when`(addNoteUseCase.invoke(title, content)).thenReturn(Result.success(expectedNote))

        // When
        viewModel.insertNote(title, content)

        // Then
        verify(addNoteUseCase).invoke(title, content)
        verify(getAllNotesUseCase, atLeastOnce()).invoke()
    }

    @Test
    fun testDeleteNote() = runTest {
        // Given
        val note = Note(id = 1, title = "Test", content = "Content")

        `when`(deleteNoteUseCase.invoke(note)).thenReturn(Result.success(Unit))

        // When
        viewModel.deleteNote(note)

        // Then
        verify(deleteNoteUseCase).invoke(note)
        verify(getAllNotesUseCase, atLeastOnce()).invoke()
    }
}