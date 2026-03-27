package com.example.notesapp.data.datasource

import com.example.notesapp.data.NotesDataSource
import com.example.notesapp.data.database.NoteDao
import com.example.notesapp.data.model.Note
import com.example.notesapp.di.LocalDataSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@LocalDataSource
class LocalNotesDataSource @Inject constructor(
    private val noteDao: NoteDao
) : NotesDataSource {

    override fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    override suspend fun insertNote(note: Note) = noteDao.insertNote(note)

    override suspend fun updateNote(note: Note) = noteDao.updateNote(note)

    override suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)

    override suspend fun getNoteById(id: Int): Note? = noteDao.getNoteById(id)
}