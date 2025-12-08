package com.example.journal.data.remote.provider

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * 通义千问 (Qwen) Provider
 * 使用 OpenAI 兼容接口
 */
class QwenProvider : LlmProvider {
    private val client = OkHttpClient.Builder()
        .readTimeout(60, TimeUnit.SECONDS)
        .connectTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuiltInModels.QWEN.baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(OpenAICompatibleApi::class.java)

    override suspend fun generate(prompt: String, apiKey: String): String {
        return try {
            val request = OpenAICompatibleRequest(
                model = BuiltInModels.QWEN.defaultModel,
                messages = listOf(
                    OpenAICompatibleMessage(role = "user", content = prompt)
                )
            )

            val response = api.chatCompletions(
                authorization = "Bearer $apiKey",
                request = request
            )

            if (response.isSuccessful && response.body() != null) {
                val choices = response.body()!!.choices
                if (choices.isNotEmpty()) {
                    choices[0].message.content
                } else {
                    throw Exception("通义千问 API 返回空响应")
                }
            } else {
                throw Exception("通义千问 API 请求失败: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            throw Exception("调用通义千问 API 时出错: ${e.message}", e)
        }
    }
}

/**
 * Moonshot (Kimi) Provider
 */
class MoonshotProvider : LlmProvider {
    private val client = OkHttpClient.Builder()
        .readTimeout(60, TimeUnit.SECONDS)
        .connectTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuiltInModels.MOONSHOT.baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(OpenAICompatibleApi::class.java)

    override suspend fun generate(prompt: String, apiKey: String): String {
        return try {
            val request = OpenAICompatibleRequest(
                model = BuiltInModels.MOONSHOT.defaultModel,
                messages = listOf(
                    OpenAICompatibleMessage(role = "user", content = prompt)
                )
            )

            val response = api.chatCompletions(
                authorization = "Bearer $apiKey",
                request = request
            )

            if (response.isSuccessful && response.body() != null) {
                val choices = response.body()!!.choices
                if (choices.isNotEmpty()) {
                    choices[0].message.content
                } else {
                    throw Exception("Moonshot API 返回空响应")
                }
            } else {
                throw Exception("Moonshot API 请求失败: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            throw Exception("调用 Moonshot API 时出错: ${e.message}", e)
        }
    }
}

/**
 * 智谱 GLM Provider
 */
class ZhipuProvider : LlmProvider {
    private val client = OkHttpClient.Builder()
        .readTimeout(60, TimeUnit.SECONDS)
        .connectTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuiltInModels.ZHIPU.baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(OpenAICompatibleApi::class.java)

    override suspend fun generate(prompt: String, apiKey: String): String {
        return try {
            val request = OpenAICompatibleRequest(
                model = BuiltInModels.ZHIPU.defaultModel,
                messages = listOf(
                    OpenAICompatibleMessage(role = "user", content = prompt)
                )
            )

            val response = api.chatCompletions(
                authorization = "Bearer $apiKey",
                request = request
            )

            if (response.isSuccessful && response.body() != null) {
                val choices = response.body()!!.choices
                if (choices.isNotEmpty()) {
                    choices[0].message.content
                } else {
                    throw Exception("智谱 API 返回空响应")
                }
            } else {
                throw Exception("智谱 API 请求失败: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            throw Exception("调用智谱 API 时出错: ${e.message}", e)
        }
    }
}

/**
 * Ollama 本地模型 Provider
 */
class OllamaProvider : LlmProvider {
    private val client = OkHttpClient.Builder()
        .readTimeout(120, TimeUnit.SECONDS)  // 本地模型可能更慢
        .connectTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuiltInModels.OLLAMA.baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(OpenAICompatibleApi::class.java)

    override suspend fun generate(prompt: String, apiKey: String): String {
        return try {
            val request = OpenAICompatibleRequest(
                model = BuiltInModels.OLLAMA.defaultModel,
                messages = listOf(
                    OpenAICompatibleMessage(role = "user", content = prompt)
                )
            )

            // Ollama 不需要 API Key，但为了接口统一仍传递
            val response = api.chatCompletions(
                authorization = "Bearer ollama",
                request = request
            )

            if (response.isSuccessful && response.body() != null) {
                val choices = response.body()!!.choices
                if (choices.isNotEmpty()) {
                    choices[0].message.content
                } else {
                    throw Exception("Ollama 返回空响应")
                }
            } else {
                throw Exception("Ollama 请求失败: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            throw Exception("调用 Ollama 时出错（请确保本地服务已启动）: ${e.message}", e)
        }
    }
}

// ==================== OpenAI 兼容接口定义 ====================

/**
 * OpenAI 兼容 API 接口
 * 大多数国内模型都支持 OpenAI 兼容格式
 */
interface OpenAICompatibleApi {
    @POST("chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") authorization: String,
        @Body request: OpenAICompatibleRequest
    ): Response<OpenAICompatibleResponse>
}

data class OpenAICompatibleRequest(
    val model: String,
    val messages: List<OpenAICompatibleMessage>
)

data class OpenAICompatibleMessage(
    val role: String,
    val content: String
)

data class OpenAICompatibleResponse(
    val choices: List<OpenAICompatibleChoice>
)

data class OpenAICompatibleChoice(
    val message: OpenAICompatibleMessage
)
