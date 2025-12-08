package com.example.journal.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 碎片笔记实体类
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 笔记内容
    val content: String,

    // 记录时间
    val timestamp: Long,

    // 关联的日记 ID（可选）
    val diaryId: Long? = null
)
