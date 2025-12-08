package com.example.journal.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.journal.data.local.database.entity.Diary
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {
    @Insert
    suspend fun insertDiary(diary: Diary): Long

    @Update
    suspend fun updateDiary(diary: Diary)

    @Query("SELECT * FROM diaries WHERE date = :date LIMIT 1")
    fun getDiaryByDate(date: Long): Flow<Diary?>

    @Query("DELETE FROM diaries WHERE date = :date")
    suspend fun deleteDiaryByDate(date: Long)

    @Query("DELETE FROM diaries WHERE id = :id")
    suspend fun deleteDiaryById(id: Long)

    @Query("SELECT * FROM diaries ORDER BY date DESC, createdAt DESC")
    fun getAllDiaries(): Flow<List<Diary>>

    @Query("SELECT * FROM diaries WHERE id = :id")
    fun getDiaryById(id: Long): Flow<Diary?>

    @Query("SELECT * FROM diaries ORDER BY date DESC LIMIT :limit")
    fun getRecentDiaries(limit: Int): Flow<List<Diary>>

    // ==================== 搜索功能 ====================

    /**
     * 搜索日记内容
     */
    @Query("SELECT * FROM diaries WHERE content LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchByContent(query: String): Flow<List<Diary>>

    /**
     * 按日期范围查询
     */
    @Query("SELECT * FROM diaries WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getDiariesByDateRange(startDate: Long, endDate: Long): Flow<List<Diary>>

    /**
     * 按情绪标签筛选
     */
    @Query("SELECT * FROM diaries WHERE moodLabel = :moodLabel ORDER BY date DESC")
    fun getDiariesByMood(moodLabel: String): Flow<List<Diary>>

    /**
     * 获取日记总数
     */
    @Query("SELECT COUNT(*) FROM diaries")
    fun getDiaryCount(): Flow<Int>
}

