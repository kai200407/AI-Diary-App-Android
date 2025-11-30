package com.example.journal

import android.content.Context

/**
 * LLM 管理器
 * 负责根据用户设置选择合适的 AI 模型并生成日记
 */
class LlmManager(private val context: Context) {
    private val openAIProvider = OpenAIProvider()
    private val deepSeekProvider = DeepSeekProvider()

    /**
     * 生成日记
     * 
     * @param notes 笔记列表
     * @return 生成的日记内容，如果出错则返回错误信息
     */
    suspend fun generateDiary(notes: List<String>): String {
        // 从 SettingsManager 获取 API Key 和模型类型
        val apiKey = SettingsManager.getApiKey(context)
        val aiModel = SettingsManager.getAiModel(context)

        // 检查 API Key 是否已设置
        if (apiKey.isBlank()) {
            return "错误：请先在设置中配置 API 密钥"
        }

        // 根据模型类型选择 Provider
        val provider = when (aiModel) {
            "OpenAI" -> openAIProvider
            "DeepSeek" -> deepSeekProvider
            else -> {
                // 如果模型名称不匹配，默认使用 OpenAI
                openAIProvider
            }
        }

        // 将笔记列表整合成完整的 Prompt
        val prompt = buildPrompt(notes)

        // 调用所选 Provider 的 generate 函数
        return try {
            provider.generate(prompt, apiKey)
        } catch (e: Exception) {
            "生成日记时出错：${e.message}"
        }
    }

    /**
     * 构建提示词
     * 
     * @param notes 笔记列表
     * @return 完整的提示词
     */
    private fun buildPrompt(notes: List<String>): String {
        if (notes.isEmpty()) {
            return "请根据以下内容生成一篇日记：\n\n今天没有记录任何想法。"
        }

        val notesText = notes.joinToString("\n") { "- $it" }
        
        return """
            请根据以下内容生成一篇完整的日记。要求：
            1. 语言自然流畅，富有感情
            2. 结构清晰，有开头、主体和结尾
            3. 总结今天的想法和感受
            4. 使用第一人称写作
            
            今天的笔记内容：
            $notesText
        """.trimIndent()
    }
}

