package com.example.journal.data.repository

import com.example.journal.data.local.database.dao.NoteDao
import com.example.journal.data.local.database.entity.Note
import kotlinx.coroutines.flow.Flow

/**
 * 笔记仓库 - 负责笔记数据的存取
 */
class NoteRepository(private val noteDao: NoteDao) {

    fun getTodayNotes(startOfDay: Long): Flow<List<Note>> {
        return noteDao.getTodayNotes(startOfDay)
    }

    fun getNotesByDiaryId(diaryId: Long): Flow<List<Note>> {
        return noteDao.getNotesByDiaryId(diaryId)
    }

    fun getAllNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes()
    }

    suspend fun insertNote(note: Note): Long {
        return noteDao.insertNote(note)
    }

    suspend fun updateNote(note: Note) {
        noteDao.updateNote(note)
    }

    suspend fun deleteNoteById(id: Long) {
        noteDao.deleteNoteById(id)
    }

    suspend fun deleteNote(note: Note) {
        noteDao.deleteNote(note)
    }

    // ==================== 历史查询方法 ====================

    fun getNotesByDateRange(startTime: Long, endTime: Long): Flow<List<Note>> {
        return noteDao.getNotesByDateRange(startTime, endTime)
    }

    fun getAllNoteDates(): Flow<List<Long>> {
        return noteDao.getAllNoteDates()
    }

    fun getNoteCount(): Flow<Int> {
        return noteDao.getNoteCount()
    }

    suspend fun getNoteCountByDate(startTime: Long, endTime: Long): Int {
        return noteDao.getNoteCountByDate(startTime, endTime)
    }

    fun searchNotes(query: String): Flow<List<Note>> {
        return noteDao.searchNotes(query)
    }
}

