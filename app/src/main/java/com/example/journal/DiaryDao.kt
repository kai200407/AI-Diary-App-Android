package com.example.journal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * 日记数据访问对象
 */
@Dao
interface DiaryDao {

    /**
     * 插入日记，返回生成的 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiary(diary: Diary): Long

    /**
     * 根据日期获取日记
     * 返回 Flow 以便 UI 实时响应
     */
    @Query("SELECT * FROM diaries WHERE date = :date LIMIT 1")
    fun getDiaryByDate(date: Long): Flow<Diary?>

    /**
     * 删除指定日期的日记（用于重新生成时清理旧数据）
     */
    @Query("DELETE FROM diaries WHERE date = :date")
    suspend fun deleteDiaryByDate(date: Long)

    /**
     * 获取所有日记（按日期降序）
     */
    @Query("SELECT * FROM diaries ORDER BY date DESC")
    fun getAllDiaries(): Flow<List<Diary>>

    /**
     * 根据 ID 获取日记
     */
    @Query("SELECT * FROM diaries WHERE id = :id")
    fun getDiaryById(id: Long): Flow<Diary?>

    /**
     * 获取最近 N 篇日记，按 date DESC, createdAt DESC 排序
     */
    @Query("SELECT * FROM diaries ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun getRecentDiaries(limit: Int): Flow<List<Diary>>
}
