package com.example.kotlin_module5.domain.usecase

import com.example.module5taskspart3.domain.model.TodoItem
import com.example.module5taskspart3.domain.repository.TodoRepository

class AddTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(todo: TodoItem) = repository.addTodo(todo)
}