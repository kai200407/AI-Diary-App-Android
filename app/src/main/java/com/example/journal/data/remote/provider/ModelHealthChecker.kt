package com.example.journal.data.remote.provider

import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

/**
 * 模型健康状态
 */
data class ModelHealthStatus(
    val modelId: String,
    val isHealthy: Boolean,
    val lastCheckTime: Long = System.currentTimeMillis(),
    val lastError: String? = null,
    val responseTimeMs: Long = -1
)

/**
 * 模型健康检查器 - 检测模型可用性并管理降级逻辑
 */
object ModelHealthChecker {
    private val healthCache = ConcurrentHashMap<String, ModelHealthStatus>()
    private const val HEALTH_CHECK_TIMEOUT_MS = 10000L  // 10秒超时
    private const val CACHE_VALID_DURATION_MS = 5 * 60 * 1000L  // 5分钟缓存有效期

    /**
     * 检查模型健康状态
     */
    suspend fun checkHealth(modelId: String, apiKey: String): ModelHealthStatus {
        // 检查缓存
        val cached = healthCache[modelId]
        if (cached != null && System.currentTimeMillis() - cached.lastCheckTime < CACHE_VALID_DURATION_MS) {
            return cached
        }

        val provider = ModelRegistry.getProvider(modelId)
        if (provider == null) {
            return ModelHealthStatus(
                modelId = modelId,
                isHealthy = false,
                lastError = "Provider not found"
            ).also { healthCache[modelId] = it }
        }

        val startTime = System.currentTimeMillis()

        return try {
            // 使用简短测试提示词
            val result = withTimeoutOrNull(HEALTH_CHECK_TIMEOUT_MS) {
                provider.generate("Hi", apiKey)
            }

            val responseTime = System.currentTimeMillis() - startTime

            if (result != null) {
                ModelHealthStatus(
                    modelId = modelId,
                    isHealthy = true,
                    responseTimeMs = responseTime
                )
            } else {
                ModelHealthStatus(
                    modelId = modelId,
                    isHealthy = false,
                    lastError = "请求超时",
                    responseTimeMs = responseTime
                )
            }
        } catch (e: Exception) {
            ModelHealthStatus(
                modelId = modelId,
                isHealthy = false,
                lastError = e.message ?: "Unknown error",
                responseTimeMs = System.currentTimeMillis() - startTime
            )
        }.also { healthCache[modelId] = it }
    }

    /**
     * 获取缓存的健康状态
     */
    fun getCachedStatus(modelId: String): ModelHealthStatus? {
        return healthCache[modelId]
    }

    /**
     * 清除健康状态缓存
     */
    fun clearCache() {
        healthCache.clear()
    }

    /**
     * 标记模型为不健康（当调用失败时）
     */
    fun markUnhealthy(modelId: String, error: String) {
        healthCache[modelId] = ModelHealthStatus(
            modelId = modelId,
            isHealthy = false,
            lastError = error
        )
    }

    /**
     * 标记模型为健康（当调用成功时）
     */
    fun markHealthy(modelId: String, responseTimeMs: Long) {
        healthCache[modelId] = ModelHealthStatus(
            modelId = modelId,
            isHealthy = true,
            responseTimeMs = responseTimeMs
        )
    }
}

/**
 * 降级策略 Provider - 支持自动故障转移
 */
class FallbackLlmProvider(
    private val primaryModelId: String,
    private val fallbackModelIds: List<String> = listOf("deepseek", "qwen", "zhipu")
) : LlmProvider {

    override suspend fun generate(prompt: String, apiKey: String): String {
        // 首先尝试主模型
        val startTime = System.currentTimeMillis()
        try {
            val provider = ModelRegistry.getProvider(primaryModelId)
                ?: throw Exception("Primary provider not found: $primaryModelId")
            
            val result = provider.generate(prompt, apiKey)
            
            // 标记为健康
            ModelHealthChecker.markHealthy(
                primaryModelId,
                System.currentTimeMillis() - startTime
            )
            
            return result
        } catch (e: Exception) {
            // 标记为不健康
            ModelHealthChecker.markUnhealthy(primaryModelId, e.message ?: "Unknown error")
            
            // 尝试降级模型
            for (fallbackId in fallbackModelIds) {
                if (fallbackId == primaryModelId) continue
                
                try {
                    val fallbackProvider = ModelRegistry.getProvider(fallbackId) ?: continue
                    val fallbackStart = System.currentTimeMillis()
                    val result = fallbackProvider.generate(prompt, apiKey)
                    
                    // 标记降级模型为健康
                    ModelHealthChecker.markHealthy(
                        fallbackId,
                        System.currentTimeMillis() - fallbackStart
                    )
                    
                    return result
                } catch (fallbackError: Exception) {
                    ModelHealthChecker.markUnhealthy(fallbackId, fallbackError.message ?: "Unknown error")
                    continue
                }
            }
            
            // 所有模型都失败
            throw Exception("所有模型均不可用。主模型错误: ${e.message}")
        }
    }
}

/**
 * 智能模型选择器 - 根据健康状态选择最佳模型
 */
object SmartModelSelector {
    /**
     * 选择最佳可用模型
     * 优先级：用户选择 > 已知健康的模型 > 默认模型
     */
    fun selectBestModel(
        preferredModelId: String,
        availableApiKeys: Map<String, String>  // modelId -> apiKey
    ): String {
        // 1. 检查首选模型是否可用
        val preferredStatus = ModelHealthChecker.getCachedStatus(preferredModelId)
        if (preferredStatus == null || preferredStatus.isHealthy) {
            if (availableApiKeys.containsKey(preferredModelId) || 
                !ModelRegistry.getConfig(preferredModelId)?.requiresApiKey!!) {
                return preferredModelId
            }
        }

        // 2. 查找其他健康的模型
        for ((modelId, _) in availableApiKeys) {
            val status = ModelHealthChecker.getCachedStatus(modelId)
            if (status == null || status.isHealthy) {
                return modelId
            }
        }

        // 3. 回退到首选模型（可能是缓存过期了）
        return preferredModelId
    }

    /**
     * 获取所有模型的健康状态摘要
     */
    fun getHealthSummary(): Map<String, ModelHealthStatus?> {
        return BuiltInModels.ALL.associate { config ->
            config.id to ModelHealthChecker.getCachedStatus(config.id)
        }
    }
}
