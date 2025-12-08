package com.example.journal.data.repository

import com.example.journal.data.local.database.dao.DiaryDao
import com.example.journal.data.local.database.entity.Diary
import kotlinx.coroutines.flow.Flow

/**
 * 日记仓库 - 负责日记数据的存取
 */
class DiaryRepository(private val diaryDao: DiaryDao) {

    fun getAllDiaries(): Flow<List<Diary>> {
        return diaryDao.getAllDiaries()
    }

    fun getDiaryById(id: Long): Flow<Diary?> {
        return diaryDao.getDiaryById(id)
    }

    fun getDiaryByDate(date: Long): Flow<Diary?> {
        return diaryDao.getDiaryByDate(date)
    }

    fun getRecentDiaries(limit: Int): Flow<List<Diary>> {
        return diaryDao.getRecentDiaries(limit)
    }

    suspend fun insertDiary(diary: Diary): Long {
        return diaryDao.insertDiary(diary)
    }

    suspend fun updateDiary(diary: Diary) {
        diaryDao.updateDiary(diary)
    }

    suspend fun deleteDiaryById(id: Long) {
        diaryDao.deleteDiaryById(id)
    }

    suspend fun deleteDiaryByDate(date: Long) {
        diaryDao.deleteDiaryByDate(date)
    }

    /**
     * 搜索日记内容
     */
    fun searchByContent(query: String): Flow<List<Diary>> {
        return diaryDao.searchByContent(query)
    }

    /**
     * 按日期范围查询
     */
    fun getDiariesByDateRange(startDate: Long, endDate: Long): Flow<List<Diary>> {
        return diaryDao.getDiariesByDateRange(startDate, endDate)
    }
}
