package com.example.journal.util

/**
 * 常量定义
 */
object Constants {
    // 导航路由
    object Routes {
        const val DIARY_LIST = "diaryList"
        const val TODAY = "today"
        const val DIARY_DETAIL = "diaryDetail/{diaryId}"
        const val MOOD_TREND = "moodTrend"
        const val SETTINGS = "settings"
        const val NOTE_HISTORY = "noteHistory"
        const val TODO_LIST = "todoList"

        fun diaryDetail(diaryId: Long) = "diaryDetail/$diaryId"
    }

    // AI 模型选项
    val AI_PROVIDERS = listOf("OpenAI", "DeepSeek")

    // 情绪评分范围
    const val MOOD_SCORE_MIN = -2
    const val MOOD_SCORE_MAX = 2

    // 待办事项最大数量
    const val MAX_TODO_COUNT = 10

    // 最近日记数量（用于情绪趋势）
    const val RECENT_DIARY_LIMIT = 7
}

