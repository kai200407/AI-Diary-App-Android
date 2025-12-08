package com.example.journal.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import com.example.journal.data.local.database.entity.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun insertNote(note: Note)

    @Update
    suspend fun updateNote(note: Note)

    @Query("SELECT * FROM notes WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayNotes(startOfDay: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE diaryId = :diaryId ORDER BY timestamp DESC")
    fun getNotesByDiaryId(diaryId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
}
