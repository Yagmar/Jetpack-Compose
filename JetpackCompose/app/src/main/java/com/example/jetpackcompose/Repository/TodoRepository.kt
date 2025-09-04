package com.example.jetpackcompose.Repository

import com.example.jetpackcompose.Model.Todo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

interface TodoRepository {
    val todos: StateFlow<List<Todo>>
    fun add(title: String)
    fun toggle(id: Long)
    fun remove(id: Long)
}

class  InMemoryTodoRepository : TodoRepository {

    private val _todos = MutableStateFlow<List<Todo>>(emptyList())
    override val todos: StateFlow<List<Todo>> = _todos

    private var nextId = 1L

    override fun add(title: String) {
        if (title.isBlank()) return
        val todo = Todo(id = nextId++, title = title.trim())
        _todos.update { it + todo }
    }

    override fun toggle(id: Long) {
        _todos.update { list ->
            list.map { if (it.id == id) it.copy(done = !it.done) else it }
        }
    }

    override fun remove(id: Long) {
        _todos.update { list -> list.filterNot { it.id == id } }
    }
}


