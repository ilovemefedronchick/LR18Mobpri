package com.example.notesapp.data.repository

import com.example.notesapp.data.NotesDataSource
import com.example.notesapp.data.model.Note
import com.example.notesapp.di.IoDispatcher
import com.example.notesapp.di.LocalDataSource
import com.example.notesapp.di.RemoteDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Репозиторий для работы с заметками
 * Использует два источника данных: локальный (Room) и удаленный (мок-сервер)
 * Реализует стратегию: сначала локально, потом синхронизация с удаленным
 */
@Singleton
class NotesRepository @Inject constructor(
    @LocalDataSource private val localDataSource: NotesDataSource,
    @RemoteDataSource private val remoteDataSource: NotesDataSource,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    /**
     * Получение всех заметок
     * Сначала загружает из локального источника
     * Если локально пусто, пытается синхронизировать с удаленным
     */
    fun getAllNotes(): Flow<List<Note>> {
        return localDataSource.getAllNotes()
            .map { localNotes ->
                // Если локальные заметки пусты, пробуем загрузить из удаленного
                if (localNotes.isEmpty()) {
                    syncNotesFromRemote()
                }
                localNotes
            }
            .catch { e ->
                // В случае ошибки логируем и возвращаем пустой список
                println("Error loading notes: ${e.message}")
                emit(emptyList())
            }
            .flowOn(ioDispatcher)
    }

    /**
     * Добавление новой заметки
     * Сначала сохраняет локально, затем пытается синхронизировать с удаленным сервером
     */
    suspend fun insertNote(note: Note) {
        withContext(ioDispatcher) {
            try {
                // 1. Сохраняем локально
                localDataSource.insertNote(note)

                // 2. Пытаемся синхронизировать с удаленным сервером
                try {
                    remoteDataSource.insertNote(note)
                    // 3. Если успешно, обновляем статус синхронизации
                    val syncedNote = note.copy(isSynced = true)
                    localDataSource.updateNote(syncedNote)
                } catch (e: Exception) {
                    // Если синхронизация не удалась, заметка останется с isSynced = false
                    // В реальном приложении здесь можно добавить механизм retry или очередь
                    println("Failed to sync note: ${e.message}")
                }
            } catch (e: Exception) {
                println("Failed to insert note locally: ${e.message}")
                throw e
            }
        }
    }

    /**
     * Обновление существующей заметки
     * Обновляет локально и пытается синхронизировать с удаленным
     */
    suspend fun updateNote(note: Note) {
        withContext(ioDispatcher) {
            try {
                // 1. Обновляем локально
                localDataSource.updateNote(note)

                // 2. Пытаемся синхронизировать с удаленным
                try {
                    remoteDataSource.updateNote(note)
                    // 3. Обновляем статус синхронизации
                    val syncedNote = note.copy(isSynced = true)
                    localDataSource.updateNote(syncedNote)
                } catch (e: Exception) {
                    println("Failed to sync update: ${e.message}")
                }
            } catch (e: Exception) {
                println("Failed to update note locally: ${e.message}")
                throw e
            }
        }
    }

    /**
     * Удаление заметки
     * Удаляет локально и пытается синхронизировать с удаленным
     */
    suspend fun deleteNote(note: Note) {
        withContext(ioDispatcher) {
            try {
                // 1. Удаляем локально
                localDataSource.deleteNote(note)

                // 2. Пытаемся синхронизировать с удаленным
                try {
                    remoteDataSource.deleteNote(note)
                } catch (e: Exception) {
                    println("Failed to sync delete: ${e.message}")
                }
            } catch (e: Exception) {
                println("Failed to delete note locally: ${e.message}")
                throw e
            }
        }
    }

    /**
     * Получение заметки по ID
     */
    suspend fun getNoteById(id: Int): Note? {
        return withContext(ioDispatcher) {
            try {
                localDataSource.getNoteById(id)
            } catch (e: Exception) {
                println("Failed to get note by id: ${e.message}")
                null
            }
        }
    }

    /**
     * Синхронизация заметок из удаленного источника
     * Загружает все заметки с сервера и сохраняет локально
     */
    private suspend fun syncNotesFromRemote() {
        try {
            remoteDataSource.getAllNotes().collect { remoteNotes ->
                remoteNotes.forEach { note ->
                    localDataSource.insertNote(note)
                }
            }
        } catch (e: Exception) {
            println("Failed to sync from remote: ${e.message}")
        }
    }
}