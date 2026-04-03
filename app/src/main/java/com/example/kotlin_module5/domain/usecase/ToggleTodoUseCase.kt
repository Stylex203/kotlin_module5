package com.example.kotlin_module5.domain.usecase

import com.example.kotlin_module5.domain.repository.TodoRepository
import com.example.kotlin_module5.domain.model.TodoItem

class ToggleTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(todo: TodoItem) {
        repository.updateTodo(todo.copy(isCompleted = !todo.isCompleted))
    }
}