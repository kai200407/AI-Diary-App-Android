package com.example.journal.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import com.example.journal.data.local.database.entity.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun insertNote(note: Note): Long

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("SELECT * FROM notes WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayNotes(startOfDay: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE diaryId = :diaryId ORDER BY timestamp DESC")
    fun getNotesByDiaryId(diaryId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    // ==================== 历史查询方法 ====================

    /**
     * 获取指定日期范围内的笔记
     */
    @Query("SELECT * FROM notes WHERE timestamp >= :startTime AND timestamp < :endTime ORDER BY timestamp DESC")
    fun getNotesByDateRange(startTime: Long, endTime: Long): Flow<List<Note>>

    /**
     * 获取所有有笔记的日期（去重，按日期倒序）
     * 返回每天开始的时间戳
     */
    @Query("""
        SELECT DISTINCT (timestamp / 86400000) * 86400000 as dayStart 
        FROM notes 
        ORDER BY dayStart DESC
    """)
    fun getAllNoteDates(): Flow<List<Long>>

    /**
     * 获取笔记总数
     */
    @Query("SELECT COUNT(*) FROM notes")
    fun getNoteCount(): Flow<Int>

    /**
     * 获取指定日期的笔记数量
     */
    @Query("SELECT COUNT(*) FROM notes WHERE timestamp >= :startTime AND timestamp < :endTime")
    suspend fun getNoteCountByDate(startTime: Long, endTime: Long): Int

    /**
     * 搜索笔记内容
     */
    @Query("SELECT * FROM notes WHERE content LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchNotes(query: String): Flow<List<Note>>
}

