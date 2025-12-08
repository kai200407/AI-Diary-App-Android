package com.example.journal.data.remote.provider

/**
 * LLM 提供商接口
 */
interface LlmProvider {
    suspend fun generate(prompt: String, apiKey: String): String
}
