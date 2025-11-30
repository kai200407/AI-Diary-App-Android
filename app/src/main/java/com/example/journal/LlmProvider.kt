package com.example.journal

/**
 * LLM 提供商接口
 * 定义了统一的 AI 模型调用接口
 */
interface LlmProvider {
    /**
     * 生成 AI 内容
     * 
     * @param prompt 用户输入的提示词
     * @param apiKey API 密钥
     * @return AI 生成的内容
     */
    suspend fun generate(prompt: String, apiKey: String): String
}

/**
 * LLM 类型枚举
 */
enum class LlmType {
    OPEN_AI,
    DEEPSEEK
}

