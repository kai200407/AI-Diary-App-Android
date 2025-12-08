package com.example.journal.data.remote.provider

/**
 * LLM 模型配置
 */
data class ModelConfig(
    val id: String,              // 唯一标识 "openai", "deepseek", "qwen"
    val name: String,            // 显示名称 "OpenAI GPT-4"
    val baseUrl: String,         // API 基础地址
    val defaultModel: String,    // 默认模型名
    val description: String,     // 模型描述
    val requiresApiKey: Boolean = true,  // 是否需要 API Key
    val supportsStream: Boolean = false,  // 是否支持流式输出
    val priceHint: String = "",  // 费用提示
    val isBuiltIn: Boolean = true  // 是否为内置模型
)

/**
 * 内置模型配置列表
 */
object BuiltInModels {
    val OPENAI = ModelConfig(
        id = "openai",
        name = "OpenAI GPT",
        baseUrl = "https://api.openai.com/",
        defaultModel = "gpt-3.5-turbo",
        description = "强大的通用语言模型，适合英文和多语言写作",
        priceHint = "按量计费，需翻墙"
    )

    val DEEPSEEK = ModelConfig(
        id = "deepseek",
        name = "DeepSeek",
        baseUrl = "https://api.deepseek.com/",
        defaultModel = "deepseek-chat",
        description = "国产大模型，中文表达自然，性价比高",
        priceHint = "按量计费，国内直连"
    )

    val QWEN = ModelConfig(
        id = "qwen",
        name = "通义千问 (Qwen)",
        baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1/",
        defaultModel = "qwen-turbo",
        description = "阿里云大模型，中文理解出色，适合日记写作",
        priceHint = "按量计费，国内直连"
    )

    val MOONSHOT = ModelConfig(
        id = "moonshot",
        name = "Moonshot (Kimi)",
        baseUrl = "https://api.moonshot.cn/v1/",
        defaultModel = "moonshot-v1-8k",
        description = "月之暗面大模型，擅长长文本处理",
        priceHint = "按量计费，国内直连"
    )

    val ZHIPU = ModelConfig(
        id = "zhipu",
        name = "智谱 GLM",
        baseUrl = "https://open.bigmodel.cn/api/paas/v4/",
        defaultModel = "glm-4-flash",
        description = "智谱 AI 大模型，多模态能力强",
        priceHint = "按量计费，国内直连"
    )

    val OLLAMA = ModelConfig(
        id = "ollama",
        name = "本地模型 (Ollama)",
        baseUrl = "http://localhost:11434/v1/",
        defaultModel = "llama3.2",
        description = "本地部署模型，完全免费，需自行安装 Ollama",
        requiresApiKey = false,
        priceHint = "免费，需本地部署"
    )

    val ALL = listOf(OPENAI, DEEPSEEK, QWEN, MOONSHOT, ZHIPU, OLLAMA)
}
