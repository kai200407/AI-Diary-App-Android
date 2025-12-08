package com.example.journal.domain.template

import com.example.journal.util.DateUtils

/**
 * 模板引擎 - 渲染提示词模板
 */
object TemplateEngine {

    /**
     * 渲染模板
     * @param template 模板对象
     * @param params 参数映射
     * @return 渲染后的提示词
     */
    fun render(template: PromptTemplate, params: Map<String, String>): String {
        return render(template.template, params)
    }

    /**
     * 渲染模板字符串
     * @param templateString 模板字符串
     * @param params 参数映射
     * @return 渲染后的字符串
     */
    fun render(templateString: String, params: Map<String, String>): String {
        var result = templateString

        // 替换所有参数
        for ((key, value) in params) {
            result = result.replace("{{$key}}", value)
        }

        // 替换默认值
        result = applyDefaults(result)

        return result
    }

    /**
     * 为未填充的占位符应用默认值
     */
    private fun applyDefaults(template: String): String {
        var result = template

        // 日期默认为今天
        if (result.contains(TemplatePlaceholders.DATE)) {
            result = result.replace(
                TemplatePlaceholders.DATE,
                DateUtils.formatDate(System.currentTimeMillis())
            )
        }

        // 语言默认为中文
        if (result.contains(TemplatePlaceholders.LANGUAGE)) {
            result = result.replace(TemplatePlaceholders.LANGUAGE, "中文")
        }

        // 清理未填充的占位符
        result = result.replace(Regex("\\{\\{[A-Z_]+\\}\\}"), "")

        return result
    }

    /**
     * 验证模板中的占位符
     */
    fun validateTemplate(templateString: String): List<String> {
        val placeholders = Regex("\\{\\{([A-Z_]+)\\}\\}").findAll(templateString)
        return placeholders.map { it.groupValues[1] }.toList()
    }

    /**
     * 创建日记生成参数
     */
    fun createDiaryParams(
        notes: String,
        date: Long = System.currentTimeMillis(),
        weather: String? = null,
        mood: String? = null
    ): Map<String, String> {
        return buildMap {
            put("NOTES", notes)
            put("DATE", DateUtils.formatDate(date))
            weather?.let { put("WEATHER", it) }
            mood?.let { put("MOOD", it) }
        }
    }

    /**
     * 创建待办提取参数
     */
    fun createTodoParams(notes: String): Map<String, String> {
        return mapOf("NOTES" to notes)
    }

    /**
     * 创建情绪分析参数
     */
    fun createMoodParams(notes: String): Map<String, String> {
        return mapOf("NOTES" to notes)
    }
}

/**
 * 模板渲染结果
 */
data class TemplateRenderResult(
    val templateId: String,
    val renderedPrompt: String,
    val usedParams: Map<String, String>
)
