package com.example.journal.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 整篇日记实体类
 */
@Entity(tableName = "diaries")
data class Diary(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 归属日期（建议存当天的 00:00:00 时间戳）
    val date: Long,

    // AI 生成的日记内容
    val content: String,

    // 生成这篇日记的具体时间
    val createdAt: Long,

    // （可选）从日记中抽取的待办清单原始文本，每行一个待办
    val todoRaw: String? = null,

    // （可选）情绪标签，如 "开心""平静""焦虑" 等
    val moodLabel: String? = null,

    // （可选）情绪评分，例如 -2（很负面）~ 2（很正面），或 0 表示中性
    val moodScore: Int? = null
)
