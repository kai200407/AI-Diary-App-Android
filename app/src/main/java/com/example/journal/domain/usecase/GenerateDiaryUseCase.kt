package com.example.journal.domain.usecase

import android.content.Context
import com.example.journal.data.local.preferences.SettingsManager
import com.example.journal.data.remote.provider.DeepSeekProvider
import com.example.journal.data.remote.provider.LlmProvider
import com.example.journal.data.remote.provider.OpenAIProvider
import com.example.journal.domain.model.DiaryGenerationResult
import com.example.journal.domain.model.MoodResult
import com.google.gson.Gson

/**
 * 生成日记用例
 */
class GenerateDiaryUseCase(private val context: Context) {
    private val openAIProvider = OpenAIProvider()
    private val deepSeekProvider = DeepSeekProvider()
    private val gson = Gson()

    /**
     * 生成「日记 + 待办清单 + 情绪分析」
     */
    suspend fun execute(notes: List<String>): DiaryGenerationResult {
        val apiKey = SettingsManager.getApiKey(context)
        val aiModel = SettingsManager.getAiModel(context)

        if (apiKey.isBlank()) {
            throw IllegalStateException("请先在设置中配置 API 密钥")
        }

        val provider = getProvider(aiModel)
        val prompt = buildDiaryWithTodoPrompt(notes)
        val raw = provider.generate(prompt, apiKey)
        val (content, todos) = parseDiaryAndTodo(raw)
        val mood = analyzeMood(content)

        return DiaryGenerationResult(
            content = content,
            todoList = todos,
            moodLabel = mood?.label,
            moodScore = mood?.score
        )
    }

    private fun getProvider(aiModel: String): LlmProvider {
        return when (aiModel) {
            "OpenAI" -> openAIProvider
            "DeepSeek" -> deepSeekProvider
            else -> openAIProvider
        }
    }

    private suspend fun analyzeMood(content: String): MoodResult? {
        val apiKey = SettingsManager.getApiKey(context)
        if (apiKey.isBlank()) return null

        val aiModel = SettingsManager.getAiModel(context)
        val provider = getProvider(aiModel)
        val prompt = buildMoodPrompt(content)
        val raw = provider.generate(prompt, apiKey)

        return try {
            gson.fromJson(raw.trim(), MoodResult::class.java)
        } catch (_: Exception) {
            null
        }
    }

    private fun buildDiaryWithTodoPrompt(notes: List<String>): String {
        val notesText = if (notes.isEmpty()) {
            "今天我没有记录下任何具体的想法，感到有些空白。"
        } else {
            notes.joinToString("\n") { "- $it" }
        }

        return """
            # Role
            你是一位资深的日记整理师、生活记录分析师，也是我的时间管理助理。
            
            # Profile
            - 你擅长从零散、口语化的记录中，整理出一篇有情绪、有结构的今日日记。
            - 你还能从日记内容中，识别出可以执行的「待办事项」，帮助我管理生活和工作。
            
            # Task
            1. 先阅读我今天的所有碎片笔记。
            2. 帮我写一篇完整的今日日记（使用第一人称「我」，语言自然、真诚，有情绪、有细节）。
            3. 然后基于这篇日记，总结出一个「待办清单」，包含 3~10 条可执行的事项。
               - 每一条待办都要是可以实际执行的动作，例如「给 XX 回消息」「整理 XX 文档」「为 XX 预留 30 分钟思考时间」等。
               - 尽量具体，不要写成「多思考」「保持乐观」这种无法执行的句子。
            
            # Input（今天的碎片笔记）
            $notesText

            # Output 格式（非常重要，必须严格遵守）
            1. 先输出整理好的日记正文（不需要任何标题，直接开始写日记）。
            2. 日记正文结束后，单独输出一行分隔符：
               ---TODO---
            3. 分隔符下面，逐行输出待办清单，每一行以「- 」开头，例如：
               - 给 XX 发一条确认进度的消息
               - 把今天想到的产品想法整理成文档
               - 晚上 10 点前把手机放到客厅，避免继续刷视频

            注意：
            - 不要在输出中添加额外的解释或说明。
            - 不要改变分隔符文本，必须是：---TODO---
            - 待办清单最多 10 条，如果不够可以少于 10 条，也可以为空。
        """.trimIndent()
    }

    private fun buildMoodPrompt(content: String): String {
        return """
            你是一名情绪分析助手。下面会给你一篇中文日记正文，请你判断作者整体的情绪状态。

            # 日记内容
            $content

            # 任务
            1. 读懂日记的整体情绪（例如：开心、愉悦、平静、紧张、焦虑、愤怒、悲伤、失落等）。
            2. 给出一个情绪评分 score：
               -2 表示非常负面
               -1 表示略微负面
                0 表示整体中性
                1 表示略微正面
                2 表示非常正面

            # 输出要求（务必严格遵守）
            - 只输出一个 JSON 对象，不要输出任何多余的文字。
            - JSON 格式如下：
              {"label": "开心", "score": 2}
            - label 使用简短的中文情绪词。
        """.trimIndent()
    }

    private fun parseDiaryAndTodo(raw: String): Pair<String, List<String>> {
        val separator = "\n---TODO---"
        val parts = raw.split(separator, limit = 2)

        val diaryContent = parts.getOrNull(0)?.trim().orEmpty()
        val todoSection = parts.getOrNull(1)?.trim().orEmpty()

        val todos = todoSection
            .lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("- ") }
            .map { it.removePrefix("- ").trim() }
            .filter { it.isNotEmpty() }
            .take(10)
            .toList()

        return diaryContent to todos
    }
}
