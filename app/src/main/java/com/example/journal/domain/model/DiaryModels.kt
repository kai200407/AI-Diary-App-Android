package com.example.journal.domain.model

/**
 * 日记生成结果：包含日记正文、待办清单和情绪信息
 */
data class DiaryGenerationResult(
    val content: String,
    val todoList: List<String>,
    val moodLabel: String?,
    val moodScore: Int?
)

/**
 * 情绪分析结果
 */
data class MoodResult(
    val label: String,
    val score: Int
)
