package com.example.journal.util

import android.content.Context
import android.net.Uri
import com.example.journal.data.local.database.AppDatabase
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.data.local.database.entity.Note
import com.example.journal.data.local.database.entity.Todo
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 数据备份管理器
 */
object BackupManager {
    
    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    
    /**
     * 备份数据类
     */
    data class BackupData(
        val version: Int = 1,
        val createdAt: Long = System.currentTimeMillis(),
        val diaries: List<Diary>,
        val notes: List<Note>,
        val todos: List<Todo>
    )
    
    /**
     * 导出数据库为 JSON
     */
    suspend fun exportToJson(context: Context): String = withContext(Dispatchers.IO) {
        val database = AppDatabase.getDatabase(context)
        
        val diaries = database.diaryDao().getAllDiaries().first()
        val notes = database.noteDao().getAllNotes().first()
        val todos = database.todoDao().getAllTodos().first()
        
        val backupData = BackupData(
            diaries = diaries,
            notes = notes,
            todos = todos
        )
        
        gson.toJson(backupData)
    }
    
    /**
     * 从 JSON 恢复数据
     */
    suspend fun importFromJson(context: Context, json: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val backupData = gson.fromJson(json, BackupData::class.java)
            val database = AppDatabase.getDatabase(context)
            
            var importedCount = 0
            
            // 导入日记
            backupData.diaries.forEach { diary ->
                try {
                    database.diaryDao().insertDiary(diary)
                    importedCount++
                } catch (_: Exception) {
                    // 可能已存在，跳过
                }
            }
            
            // 导入笔记
            backupData.notes.forEach { note ->
                try {
                    database.noteDao().insertNote(note)
                    importedCount++
                } catch (_: Exception) {
                    // 可能已存在，跳过
                }
            }
            
            // 导入待办
            backupData.todos.forEach { todo ->
                try {
                    database.todoDao().insertTodo(todo)
                    importedCount++
                } catch (_: Exception) {
                    // 可能已存在，跳过
                }
            }
            
            Result.success(importedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 保存备份到 Downloads
     */
    suspend fun saveBackupToDownloads(context: Context): Uri? = withContext(Dispatchers.IO) {
        val json = exportToJson(context)
        val fileName = generateBackupFileName()
        ExportManager.saveToDownloads(context, json, fileName)
    }
    
    /**
     * 生成备份文件名
     */
    fun generateBackupFileName(): String {
        val dateFormatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val timestamp = dateFormatter.format(Date())
        return "ai_diary_backup_${timestamp}.json"
    }
}
