package com.example.journal.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * 待办事项优先级
 */
enum class TodoPriority {
    LOW,
    NORMAL,
    HIGH
}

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

    // 关联的日记 ID（可选，手动添加的待办可以不关联日记）
    val diaryId: Long? = null,

    // 待办内容
    val content: String,

    // 是否已完成
    val isCompleted: Boolean = false,

    // 优先级
    val priority: Int = 1, // 0=LOW, 1=NORMAL, 2=HIGH

    // 创建时间
    val createdAt: Long = System.currentTimeMillis(),

    // 完成时间
    val completedAt: Long? = null
)

