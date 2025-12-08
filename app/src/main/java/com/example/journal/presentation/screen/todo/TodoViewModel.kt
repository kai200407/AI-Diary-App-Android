package com.example.journal.presentation.screen.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.journal.data.local.database.dao.TodoDao
import com.example.journal.data.local.database.entity.Todo
import com.example.journal.data.local.database.entity.TodoPriority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 待办事项 ViewModel
 */
class TodoViewModel(
    private val todoDao: TodoDao
) : ViewModel() {

    // 未完成的待办事项
    private val _pendingTodos = MutableStateFlow<List<Todo>>(emptyList())
    val pendingTodos: StateFlow<List<Todo>> = _pendingTodos.asStateFlow()

    // 已完成的待办事项
    private val _completedTodos = MutableStateFlow<List<Todo>>(emptyList())
    val completedTodos: StateFlow<List<Todo>> = _completedTodos.asStateFlow()

    // 待办总数
    private val _totalCount = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount.asStateFlow()

    // 新增待办输入
    private val _newTodoContent = MutableStateFlow("")
    val newTodoContent: StateFlow<String> = _newTodoContent.asStateFlow()

    // 是否显示已完成
    private val _showCompleted = MutableStateFlow(false)
    val showCompleted: StateFlow<Boolean> = _showCompleted.asStateFlow()

    init {
        loadTodos()
    }

    private fun loadTodos() {
        viewModelScope.launch {
            todoDao.getPendingTodos().collect { todos ->
                _pendingTodos.value = todos
                updateTotalCount()
            }
        }
        viewModelScope.launch {
            todoDao.getCompletedTodos().collect { todos ->
                _completedTodos.value = todos
                updateTotalCount()
            }
        }
    }

    private fun updateTotalCount() {
        _totalCount.value = _pendingTodos.value.size + _completedTodos.value.size
    }

    fun updateNewTodoContent(content: String) {
        _newTodoContent.value = content
    }

    fun toggleShowCompleted() {
        _showCompleted.value = !_showCompleted.value
    }

    /**
     * 添加新待办
     */
    fun addTodo() {
        val content = _newTodoContent.value.trim()
        if (content.isBlank()) return

        viewModelScope.launch {
            val todo = Todo(
                content = content,
                priority = 1, // 1 = NORMAL (0=LOW, 1=NORMAL, 2=HIGH)
                createdAt = System.currentTimeMillis()
            )
            todoDao.insertTodo(todo)
            _newTodoContent.value = ""
        }
    }

    /**
     * 切换待办完成状态
     */
    fun toggleTodoComplete(todo: Todo) {
        viewModelScope.launch {
            val updatedTodo = todo.copy(
                isCompleted = !todo.isCompleted,
                completedAt = if (!todo.isCompleted) System.currentTimeMillis() else null
            )
            todoDao.updateTodo(updatedTodo)
        }
    }

    /**
     * 删除待办
     */
    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            todoDao.deleteTodo(todo)
        }
    }

    /**
     * 更新待办内容
     */
    fun updateTodoContent(todo: Todo, newContent: String) {
        if (newContent.isBlank()) return
        viewModelScope.launch {
            val updatedTodo = todo.copy(content = newContent)
            todoDao.updateTodo(updatedTodo)
        }
    }

    /**
     * 清除所有已完成
     */
    fun clearCompleted() {
        viewModelScope.launch {
            todoDao.deleteCompletedTodos()
        }
    }

    /**
     * ViewModel 工厂
     */
    class Factory(private val todoDao: TodoDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodoViewModel(todoDao) as T
        }
    }
}
