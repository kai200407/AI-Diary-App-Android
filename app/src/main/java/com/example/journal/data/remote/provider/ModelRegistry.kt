package com.example.journal.data.remote.provider

/**
 * 模型注册中心 - 管理所有可用的 LLM Provider
 */
object ModelRegistry {
    private val providers = mutableMapOf<String, () -> LlmProvider>()
    private val configs = mutableMapOf<String, ModelConfig>()

    init {
        // 注册内置模型
        register(BuiltInModels.OPENAI) { OpenAIProvider() }
        register(BuiltInModels.DEEPSEEK) { DeepSeekProvider() }
        register(BuiltInModels.QWEN) { QwenProvider() }
        register(BuiltInModels.MOONSHOT) { MoonshotProvider() }
        register(BuiltInModels.ZHIPU) { ZhipuProvider() }
        register(BuiltInModels.OLLAMA) { OllamaProvider() }
    }

    /**
     * 注册模型
     */
    fun register(config: ModelConfig, factory: () -> LlmProvider) {
        configs[config.id] = config
        providers[config.id] = factory
    }

    /**
     * 获取 Provider
     */
    fun getProvider(id: String): LlmProvider? {
        return providers[id]?.invoke()
    }

    /**
     * 根据显示名称获取 Provider
     */
    fun getProviderByName(name: String): LlmProvider? {
        val config = configs.values.find { it.name == name }
        return config?.let { providers[it.id]?.invoke() }
    }

    /**
     * 获取模型配置
     */
    fun getConfig(id: String): ModelConfig? {
        return configs[id]
    }

    /**
     * 获取所有模型配置
     */
    fun getAllConfigs(): List<ModelConfig> {
        return configs.values.toList()
    }

    /**
     * 获取所有模型名称（用于 UI 显示）
     */
    fun getAllModelNames(): List<String> {
        return configs.values.map { it.name }
    }

    /**
     * 根据名称获取配置
     */
    fun getConfigByName(name: String): ModelConfig? {
        return configs.values.find { it.name == name }
    }
}
