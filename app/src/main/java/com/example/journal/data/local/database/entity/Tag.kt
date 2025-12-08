package com.example.journal.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 标签实体类
 */
@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 标签名称
    val name: String,

    // 标签颜色（存储为 ARGB 整数值）
    val color: Int = 0xFF6200EE.toInt() // 默认紫色
)
