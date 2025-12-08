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

    suspend fun insertNote(note: Note) {
        noteDao.insertNote(note)
    }

    suspend fun updateNote(note: Note) {
        noteDao.updateNote(note)
    }

    suspend fun deleteNoteById(id: Long) {
        noteDao.deleteNoteById(id)
    }
}
