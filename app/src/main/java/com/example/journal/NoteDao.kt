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
     * 更新笔记 (用于更新 diaryId 等字段)
     */
    @Update
    suspend fun updateNote(note: Note)

    /**
     * 获取今天的所有笔记（从当天 00:00:00 开始）
     */
    @Query("SELECT * FROM notes WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayNotes(startOfDay: Long): Flow<List<Note>>

    /**
     * 根据日记 ID 获取与之关联的所有笔记，按时间升序
     *
     * 设计说明：
     * - 当前简单使用一对多关系：Note.diaryId 指向某篇 Diary。
     * - 一个 Note 理论上可以被多篇 Diary 复用，但那需要额外的关联表（多对多），
     *   为了保持实现简单，这里先采用一对多策略。
     */
    @Query("SELECT * FROM notes WHERE diaryId = :diaryId ORDER BY timestamp ASC")
    fun getNotesByDiaryId(diaryId: Long): Flow<List<Note>>
}
