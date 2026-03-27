package com.example.notesapp.domain.usecase

import com.example.notesapp.data.model.Note
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UseCase для удаления заметки
 * Содержит бизнес-логику удаления заметки
 */
@Singleton
class DeleteNoteUseCase @Inject constructor(
    private val repository: NotesRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    /**
     * Выполняет удаление заметки
     * @param note Заметка для удаления
     * @return Result<Unit> - успешный результат или ошибка
     */
    suspend operator fun invoke(note: Note): Result<Unit> {
        return withContext(ioDispatcher) {
            try {
                // Валидация
                if (note.id <= 0) {
                    return@withContext Result.failure(IllegalArgumentException("Неверный ID заметки"))
                }

                // Удаляем через репозиторий
                repository.deleteNote(note)

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}