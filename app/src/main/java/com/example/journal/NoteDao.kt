package com.example.journal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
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
     * 获取今天的所有笔记
     * 根据时间戳判断是否为今天（从今天 00:00:00 开始）
     */
    @Query("SELECT * FROM notes WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayNotes(startOfDay: Long): Flow<List<Note>>
}

