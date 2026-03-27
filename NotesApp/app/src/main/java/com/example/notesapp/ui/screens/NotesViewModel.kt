package com.example.notesapp.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.model.Note
import com.example.notesapp.domain.usecase.AddNoteUseCase
import com.example.notesapp.domain.usecase.DeleteNoteUseCase
import com.example.notesapp.domain.usecase.GetAllNotesUseCase
import com.example.notesapp.di.IoDispatcher
import com.example.notesapp.di.MainDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана заметок
 * Получает зависимости через Hilt
 */
@HiltViewModel
class NotesViewModel @Inject constructor(
    private val getAllNotesUseCase: GetAllNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher
) : ViewModel() {

    // Состояние: список заметок
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    // Состояние: загрузка
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Состояние: ошибка
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Инициализация: загружаем заметки при создании ViewModel
    init {
        loadNotes()
    }

    /**
     * Загрузка всех заметок
     */
    fun loadNotes() {
        viewModelScope.launch(mainDispatcher) {
            _isLoading.value = true
            _error.value = null

            getAllNotesUseCase()
                .catch { e ->
                    _error.value = e.message ?: "Ошибка загрузки заметок"
                    _isLoading.value = false
                }
                .collect { notesList ->
                    _notes.value = notesList
                    _isLoading.value = false
                }
        }
    }

    /**
     * Добавление новой заметки
     * @param title Заголовок заметки
     * @param content Содержимое заметки
     */
    fun insertNote(title: String, content: String) {
        viewModelScope.launch(mainDispatcher) {
            _isLoading.value = true
            _error.value = null

            val result = addNoteUseCase(title, content)
            result.onSuccess {
                // При успешном добавлении перезагружаем список
                loadNotes()
            }.onFailure { e ->
                _error.value = e.message ?: "Ошибка добавления заметки"
                _isLoading.value = false
            }
        }
    }

    /**
     * Удаление заметки
     * @param note Заметка для удаления
     */
    fun deleteNote(note: Note) {
        viewModelScope.launch(mainDispatcher) {
            _isLoading.value = true
            _error.value = null

            val result = deleteNoteUseCase(note)
            result.onSuccess {
                // При успешном удалении перезагружаем список
                loadNotes()
            }.onFailure { e ->
                _error.value = e.message ?: "Ошибка удаления заметки"
                _isLoading.value = false
            }
        }
    }

    /**
     * Очистка сообщения об ошибке
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Обновление заметки (для будущего функционала)
     */
    fun updateNote(note: Note) {
        viewModelScope.launch(mainDispatcher) {
            _isLoading.value = true
            _error.value = null

            // Здесь можно добавить UpdateNoteUseCase
            // Пока просто перезагружаем список
            loadNotes()
        }
    }
}