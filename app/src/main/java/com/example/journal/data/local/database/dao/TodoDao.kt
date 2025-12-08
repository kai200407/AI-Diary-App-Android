package com.example.journal.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.journal.data.local.database.entity.Todo
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Insert
    suspend fun insertTodo(todo: Todo): Long

    @Insert
    suspend fun insertTodos(todos: List<Todo>)

    @Update
    suspend fun updateTodo(todo: Todo)

    @Query("DELETE FROM todos WHERE id = :todoId")
    suspend fun deleteTodoById(todoId: Long)

    @Query("DELETE FROM todos WHERE diaryId = :diaryId")
    suspend fun deleteTodosByDiaryId(diaryId: Long)

    @Query("SELECT * FROM todos WHERE diaryId = :diaryId ORDER BY createdAt ASC")
    fun getTodosByDiaryId(diaryId: Long): Flow<List<Todo>>

    @Query("SELECT * FROM todos WHERE isCompleted = 0 ORDER BY createdAt DESC")
    fun getUncompletedTodos(): Flow<List<Todo>>

    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    fun getAllTodos(): Flow<List<Todo>>

    @Query("SELECT COUNT(*) FROM todos WHERE isCompleted = 0")
    fun getUncompletedTodoCount(): Flow<Int>

    @Query("UPDATE todos SET isCompleted = :isCompleted WHERE id = :todoId")
    suspend fun updateTodoCompletion(todoId: Long, isCompleted: Boolean)
}
