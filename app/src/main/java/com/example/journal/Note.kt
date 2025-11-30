package com.example.journal

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 笔记实体类
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val timestamp: Long
)

