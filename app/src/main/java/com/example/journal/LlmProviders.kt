package com.example.journal

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// ==================== 全局网络配置 =====================
private val llmApiClient = OkHttpClient.Builder()
    .readTimeout(60, TimeUnit.SECONDS)
    .connectTimeout(60, TimeUnit.SECONDS)
    .build()


// ==================== OpenAI 数据类 ====================

/**
 * OpenAI API 请求体
 */
data class OpenAIRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<OpenAIMessage>
)

data class OpenAIMessage(
    val role: String,
    val content: String
)

/**
 * OpenAI API 响应体
 */
data class OpenAIResponse(
    val choices: List<OpenAIChoice>
)

data class OpenAIChoice(
    val message: OpenAIMessage
)

// ==================== DeepSeek 数据类 ====================

/**
 * DeepSeek API 请求体
 */
data class DeepSeekRequest(
    val model: String = "deepseek-chat",
    val messages: List<DeepSeekMessage>
)

data class DeepSeekMessage(
    val role: String,
    val content: String
)

/**
 * DeepSeek API 响应体
 */
data class DeepSeekResponse(
    val choices: List<DeepSeekChoice>
)

data class DeepSeekChoice(
    val message: DeepSeekMessage
)

// ==================== Retrofit 接口定义 ====================

/**
 * OpenAI API 接口
 */
interface OpenAIApi {
    @POST("v1/chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") authorization: String,
        @Body request: OpenAIRequest
    ): Response<OpenAIResponse>
}

/**
 * DeepSeek API 接口
 */
interface DeepSeekApi {
    @POST("v1/chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") authorization: String,
        @Body request: DeepSeekRequest
    ): Response<DeepSeekResponse>
}

// ==================== Provider 实现 ====================

/**
 * OpenAI Provider 实现
 */
class OpenAIProvider : LlmProvider {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.openai.com/")
        .client(llmApiClient) // 使用自定义的 OkHttpClient
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(OpenAIApi::class.java)

    override suspend fun generate(prompt: String, apiKey: String): String {
        try {
            val request = OpenAIRequest(
                model = "gpt-3.5-turbo",
                messages = listOf(
                    OpenAIMessage(
                        role = "user",
                        content = prompt
                    )
                )
            )

            val response = api.chatCompletions(
                authorization = "Bearer $apiKey",
                request = request
            )

            if (response.isSuccessful && response.body() != null) {
                val choices = response.body()!!.choices
                if (choices.isNotEmpty()) {
                    return choices[0].message.content
                } else {
                    throw Exception("OpenAI API 返回空响应")
                }
            } else {
                throw Exception("OpenAI API 请求失败: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            throw Exception("调用 OpenAI API 时出错: ${e.message}", e)
        }
    }
}

/**
 * DeepSeek Provider 实现
 */
class DeepSeekProvider : LlmProvider {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.deepseek.com/")
        .client(llmApiClient) // 使用自定义的 OkHttpClient
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(DeepSeekApi::class.java)

    override suspend fun generate(prompt: String, apiKey: String): String {
        try {
            val request = DeepSeekRequest(
                model = "deepseek-chat",
                messages = listOf(
                    DeepSeekMessage(
                        role = "user",
                        content = prompt
                    )
                )
            )

            val response = api.chatCompletions(
                authorization = "Bearer $apiKey",
                request = request
            )

            if (response.isSuccessful && response.body() != null) {
                val choices = response.body()!!.choices
                if (choices.isNotEmpty()) {
                    return choices[0].message.content
                } else {
                    throw Exception("DeepSeek API 返回空响应")
                }
            } else {
                throw Exception("DeepSeek API 请求失败: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            throw Exception("调用 DeepSeek API 时出错: ${e.message}", e)
        }
    }
}
