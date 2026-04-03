package com.example.kotlin_module5.domain.usecase

import com.example.kotlin_module5.domain.model.TodoItem
import com.example.kotlin_module5.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow

class GetTodosUseCase(private val repository: TodoRepository) {
    operator fun invoke(): Flow<List<TodoItem>> = repository.getTodos()
}