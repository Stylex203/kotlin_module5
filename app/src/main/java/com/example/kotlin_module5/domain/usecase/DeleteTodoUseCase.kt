package com.example.kotlin_module5.domain.usecase

import com.example.kotlin_module5.domain.model.TodoItem
import com.example.kotlin_module5.domain.repository.TodoRepository

class DeleteTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(todo: TodoItem) = repository.deleteTodo(todo)
}