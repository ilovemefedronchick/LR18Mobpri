package com.example.notesapp.data.datasource

import com.example.notesapp.data.NotesDataSource
import com.example.notesapp.data.model.Note
import com.example.notesapp.di.RemoteDataSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@RemoteDataSource
class RemoteNotesDataSource @Inject constructor() : NotesDataSource {

    private val remoteNotes = mutableListOf<Note>()

    override fun getAllNotes(): Flow<List<Note>> = flow {
        delay(1000)
        emit(remoteNotes.toList())
    }

    override suspend fun insertNote(note: Note) {
        delay(500)
        val newNote = note.copy(id = remoteNotes.size + 1)
        remoteNotes.add(newNote)
    }

    override suspend fun updateNote(note: Note) {
        delay(500)
        val index = remoteNotes.indexOfFirst { it.id == note.id }
        if (index != -1) remoteNotes[index] = note
    }

    override suspend fun deleteNote(note: Note) {
        delay(500)
        remoteNotes.removeAll { it.id == note.id }
    }

    override suspend fun getNoteById(id: Int): Note? {
        delay(500)
        return remoteNotes.find { it.id == id }
    }
}