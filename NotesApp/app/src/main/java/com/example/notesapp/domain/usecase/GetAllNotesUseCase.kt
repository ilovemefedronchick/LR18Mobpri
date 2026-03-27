package com.example.notesapp.domain.usecase

import com.example.notesapp.data.model.Note
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UseCase для получения всех заметок
 * Содержит бизнес-логику загрузки списка заметок
 */
@Singleton
class GetAllNotesUseCase @Inject constructor(
    private val repository: NotesRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    /**
     * Выполняет получение всех заметок
     * @return Flow<List<Note>> - поток со списком заметок
     */
    operator fun invoke(): Flow<List<Note>> {
        return repository.getAllNotes()
            .flowOn(ioDispatcher) // Выполняем в IO потоке
    }
}