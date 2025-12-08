package com.example.journal.domain.template

/**
 * 内置提示词模板
 */
object BuiltInTemplates {

    // ==================== 日记生成模板 ====================

    val DIARY_SIMPLE = PromptTemplate(
        id = "diary_simple",
        name = "简洁日记",
        description = "生成简洁流畅的日记，适合日常记录",
        category = TemplateCategory.DIARY_GENERATION,
        template = """
你是一个日记助手。请根据以下笔记内容，生成一篇简洁流畅的日记。

日期：{{DATE}}
笔记内容：
{{NOTES}}

要求：
1. 保持简洁，控制在 200 字以内
2. 使用第一人称
3. 语言自然流畅
4. 保留笔记中的关键信息和情感
        """.trimIndent()
    )

    val DIARY_DETAILED = PromptTemplate(
        id = "diary_detailed",
        name = "详细日记",
        description = "生成详细丰富的日记，包含更多情感描写",
        category = TemplateCategory.DIARY_GENERATION,
        template = """
你是一位专业的日记写作助手。请根据以下笔记内容，生成一篇详细、富有情感的日记。

日期：{{DATE}}
笔记内容：
{{NOTES}}

要求：
1. 详细描述一天的经历和感受
2. 字数控制在 300-500 字
3. 使用第一人称，语言要有文学性
4. 适当添加对事件的反思和感悟
5. 结尾可以有对未来的期待或思考
        """.trimIndent()
    )

    val DIARY_LITERARY = PromptTemplate(
        id = "diary_literary",
        name = "文学风格",
        description = "生成富有文学气息的日记，适合希望记录生活之美的用户",
        category = TemplateCategory.DIARY_GENERATION,
        template = """
你是一位富有文学素养的日记作家。请将以下笔记改写成一篇优美的散文式日记。

日期：{{DATE}}
笔记内容：
{{NOTES}}

写作风格要求：
1. 使用优美的文学语言，适当使用修辞手法
2. 注重意境营造和情感表达
3. 融入对生活的诗意观察
4. 字数约 300-400 字
5. 让读者能感受到生活中的美好
        """.trimIndent()
    )

    val DIARY_HUMOROUS = PromptTemplate(
        id = "diary_humorous",
        name = "幽默风格",
        description = "生成轻松幽默的日记，给生活增添乐趣",
        category = TemplateCategory.DIARY_GENERATION,
        template = """
你是一位风趣幽默的日记作家。请将以下笔记改写成一篇轻松有趣的日记。

日期：{{DATE}}
笔记内容：
{{NOTES}}

风格要求：
1. 使用轻松幽默的语调
2. 可以适当自嘲，增加趣味性
3. 用乐观的视角看待生活中的小事
4. 字数约 200-300 字
5. 让读者看完会心一笑
        """.trimIndent()
    )

    // ==================== 待办提取模板 ====================

    val TODO_EXTRACTION = PromptTemplate(
        id = "todo_extraction",
        name = "待办事项提取",
        description = "从笔记中智能提取待办事项",
        category = TemplateCategory.TODO_EXTRACTION,
        template = """
请从以下笔记内容中提取待办事项。

笔记内容：
{{NOTES}}

提取规则：
1. 识别所有表示"要做"、"需要"、"计划"、"打算"的内容
2. 每个待办事项用一行表示
3. 如果有时间信息，请标注（如"[明天]"）
4. 如果没有待办事项，回复"暂无待办事项"

输出格式：
- [ ] 待办事项1 [时间（如有）]
- [ ] 待办事项2 [时间（如有）]
        """.trimIndent()
    )

    // ==================== 情绪分析模板 ====================

    val MOOD_ANALYSIS = PromptTemplate(
        id = "mood_analysis",
        name = "情绪分析",
        description = "分析笔记中的情绪状态",
        category = TemplateCategory.MOOD_ANALYSIS,
        template = """
请分析以下笔记内容中表达的情绪状态。

笔记内容：
{{NOTES}}

请返回以下格式的分析结果（JSON格式）：
{
  "mood_score": <1-10的情绪评分，1最消极，10最积极>,
  "primary_emotion": "<主要情绪，如：开心、平静、焦虑、悲伤等>",
  "emotion_tags": ["<情绪标签1>", "<情绪标签2>"],
  "brief_analysis": "<简短的情绪分析说明，不超过50字>"
}

注意：只返回 JSON，不要其他内容。
        """.trimIndent()
    )

    // ==================== 内容总结模板 ====================

    val SUMMARY_BRIEF = PromptTemplate(
        id = "summary_brief",
        name = "简短总结",
        description = "生成一句话总结",
        category = TemplateCategory.SUMMARY,
        template = """
请用一句话总结以下内容，控制在30字以内：

{{NOTES}}
        """.trimIndent()
    )

    val SUMMARY_KEYWORDS = PromptTemplate(
        id = "summary_keywords",
        name = "关键词提取",
        description = "提取内容关键词作为标签",
        category = TemplateCategory.SUMMARY,
        template = """
请从以下内容中提取 3-5 个关键词标签。

内容：
{{NOTES}}

输出格式：以逗号分隔的关键词列表
示例：工作,会议,项目进度,午餐
        """.trimIndent()
    )

    // ==================== 所有内置模板 ====================

    val ALL_TEMPLATES = listOf(
        DIARY_SIMPLE,
        DIARY_DETAILED,
        DIARY_LITERARY,
        DIARY_HUMOROUS,
        TODO_EXTRACTION,
        MOOD_ANALYSIS,
        SUMMARY_BRIEF,
        SUMMARY_KEYWORDS
    )

    /**
     * 获取指定类别的模板
     */
    fun getByCategory(category: TemplateCategory): List<PromptTemplate> {
        return ALL_TEMPLATES.filter { it.category == category }
    }

    /**
     * 根据 ID 获取模板
     */
    fun getById(id: String): PromptTemplate? {
        return ALL_TEMPLATES.find { it.id == id }
    }

    /**
     * 获取日记生成模板
     */
    fun getDiaryTemplates(): List<PromptTemplate> {
        return getByCategory(TemplateCategory.DIARY_GENERATION)
    }
}
