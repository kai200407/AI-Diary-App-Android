package com.example.journal.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * 待办事项实体类
 */
@Entity(
    tableName = "todos",
    foreignKeys = [
        ForeignKey(
            entity = Diary::class,
            parentColumns = ["id"],
            childColumns = ["diaryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 关联的日记 ID
    val diaryId: Long,

    // 待办内容
    val content: String,

    // 是否已完成
    val isCompleted: Boolean = false,

    // 创建时间
    val createdAt: Long = System.currentTimeMillis()
)
