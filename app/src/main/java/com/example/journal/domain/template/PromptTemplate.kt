package com.example.journal.domain.template

/**
 * 提示词模板
 */
data class PromptTemplate(
    val id: String,
    val name: String,              // 模板名称
    val description: String,       // 模板描述
    val template: String,          // 模板内容，含占位符
    val category: TemplateCategory,
    val isBuiltIn: Boolean = true
)

/**
 * 模板类别
 */
enum class TemplateCategory {
    DIARY_GENERATION,   // 日记生成
    TODO_EXTRACTION,    // 待办提取
    MOOD_ANALYSIS,      // 情绪分析
    SUMMARY,            // 内容总结
    CUSTOM              // 自定义
}

/**
 * 模板占位符
 */
object TemplatePlaceholders {
    const val NOTES = "{{NOTES}}"           // 笔记内容
    const val DATE = "{{DATE}}"             // 日期
    const val WEATHER = "{{WEATHER}}"       // 天气
    const val MOOD = "{{MOOD}}"             // 心情
    const val LANGUAGE = "{{LANGUAGE}}"     // 语言
    const val STYLE = "{{STYLE}}"           // 写作风格
    const val LENGTH = "{{LENGTH}}"         // 长度要求
}
