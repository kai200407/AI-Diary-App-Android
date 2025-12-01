package com.example.journal

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 笔记实体类
 * 修改：增加 diaryId 字段关联整篇日记
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val timestamp: Long,
    
    // 新增字段：关联的日记 ID，可为空（未生成日记前为空）
    val diaryId: Long? = null
)
