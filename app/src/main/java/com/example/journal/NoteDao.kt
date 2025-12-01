package com.example.journal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 笔记数据访问对象
 */
@Dao
interface NoteDao {
    /**
     * 插入笔记
     */
    @Insert
    suspend fun insertNote(note: Note)

    /**
     * 更新笔记 (新增，用于更新 diaryId)
     */
    @Update
    suspend fun updateNote(note: Note)

    /**
     * 获取今天的所有笔记
     */
    @Query("SELECT * FROM notes WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayNotes(startOfDay: Long): Flow<List<Note>>

    /**
     * 根据日记 ID 获取关联的笔记
     */
    @Query("SELECT * FROM notes WHERE diaryId = :diaryId ORDER BY timestamp ASC")
    fun getNotesByDiaryId(diaryId: Long): Flow<List<Note>>
}
