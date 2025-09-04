package com.example.jetpackcompose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.jetpackcompose.Model.Todo
import com.example.jetpackcompose.Repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class TodoUiState(
    val todos: List<Todo> = emptyList(),
    val pendingTitle: String = ""
)

class TodoViewModel(private val repo : TodoRepository) : ViewModel(){
    // Merge repository data with local input state
    private val _pendingTitle = MutableStateFlow("")
    val uiState: StateFlow<TodoUiState> =
        combine(repo.todos, _pendingTitle) { todos, title ->
            TodoUiState(todos = todos, pendingTitle = title)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodoUiState()
        )

    fun onTitleChange(newTitle: String) { _pendingTitle.value = newTitle }

    fun onAddClick() {
        repo.add(_pendingTitle.value)
        _pendingTitle.value = ""
    }

    fun onToggle(id: Long) = repo.toggle(id)
    fun onRemove(id: Long) = repo.remove(id)




}


class TodoViewModelFactory(
    private val repo: TodoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TodoViewModel(repo) as T
    }
}

