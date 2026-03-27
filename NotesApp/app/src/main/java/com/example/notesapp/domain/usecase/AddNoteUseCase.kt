package com.example.notesapp.domain.usecase

import com.example.notesapp.data.model.Note
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UseCase для добавления новой заметки
 * Содержит бизнес-логику создания и сохранения заметки
 */
@Singleton
class AddNoteUseCase @Inject constructor(
    private val repository: NotesRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    /**
     * Выполняет добавление заметки
     * @param title Заголовок заметки
     * @param content Содержимое заметки
     * @return Result<Note> - успешный результат с созданной заметкой или ошибка
     */
    suspend operator fun invoke(title: String, content: String): Result<Note> {
        return withContext(ioDispatcher) {
            try {
                // Валидация входных данных
                if (title.isBlank()) {
                    return@withContext Result.failure(IllegalArgumentException("Заголовок не может быть пустым"))
                }
                if (content.isBlank()) {
                    return@withContext Result.failure(IllegalArgumentException("Содержимое не может быть пустым"))
                }

                // Создаем новую заметку
                val note = Note(
                    title = title,
                    content = content,
                    timestamp = System.currentTimeMillis(),
                    isSynced = false
                )

                // Сохраняем через репозиторий
                repository.insertNote(note)

                // Возвращаем успешный результат
                Result.success(note)
            } catch (e: Exception) {
                // Возвращаем ошибку
                Result.failure(e)
            }
        }
    }
}