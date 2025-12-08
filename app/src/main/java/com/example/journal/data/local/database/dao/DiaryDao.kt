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
}
