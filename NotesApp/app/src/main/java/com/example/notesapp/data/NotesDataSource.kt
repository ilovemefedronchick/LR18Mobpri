package com.example.notesapp.data

import com.example.notesapp.data.model.Note
import kotlinx.coroutines.flow.Flow

interface NotesDataSource {
    fun getAllNotes(): Flow<List<Note>>
    suspend fun insertNote(note: Note)
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun getNoteById(id: Int): Note?
}