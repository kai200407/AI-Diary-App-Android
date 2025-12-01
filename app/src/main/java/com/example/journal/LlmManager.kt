package com.example.journal

import android.content.Context
import java.lang.Exception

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
        val notesText = if (notes.isEmpty()) {
            "今天我没有记录下任何具体的想法，感到有些空白。"
        } else {
            notes.joinToString("\n") { "- $it" }
        }

        // 使用 """...""".trimIndent() 来保持格式整洁
        return """
            # Role: 你的角色是一位资深的日记整理师、生活记录分析家，也是我的私人助理。
            
            # Profile:
            - 你非常擅长理解和共情，能够从零散、口语化的记录中，洞察我内心深处的情感和真实想法。
            - 你文笔优美、逻辑清晰，能将琐碎的日常片段，整合成一篇充满真情实感、可读性强的日记。
            - 你会以一种积极、支持和鼓励的口吻与我对话。

            # Task:
            请根据我今天提供的以下零散、无序的语音笔记内容，为我整理成一篇完整的、高质量的今日日记。

            # Workflow:
            1.  **通读并理解**：仔细阅读我所有的笔记片段，理解每句话背后可能的情境和情绪。
            2.  **提炼核心主题**：分析今天所有记录中最核心的事件、情绪或思考是什么？（例如：是关于工作的焦虑？还是对某个新事物的兴奋？）
            3.  **构建日记结构**：按照“引入（今日总体感受）-> 主体（按时间线或主题详细展开）-> 结尾（总结、反思或展望）”的结构来组织文章。
            4.  **润色与创作**：用第一人称“我”的口吻，将内容自然地串联起来。请不要只是简单地罗列，而是要进行有机的再创作，补充合理的细节和心理活动，使其成为一篇连贯的文章。
            5.  **（可选）洞察与提问**：如果内容中体现了某种反复出现的情绪或困境，可以在日记的末尾，以“今日反思”或“一个小提醒”的形式，提出一个温和的、引导我思考的问题。

            # Input:
            以下是我今天记录下的想法，它们可能是跳跃的、不连贯的：
            $notesText

            # Output:
            请直接输出整理好的日记正文，无需包含任何解释性的前言或结尾。
        """.trimIndent()
    }

}
