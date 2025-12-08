package com.example.journal.data.speech

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * 语音识别状态
 */
sealed class SpeechRecognitionState {
    object Idle : SpeechRecognitionState()
    object Listening : SpeechRecognitionState()
    object Processing : SpeechRecognitionState()
    data class Result(val text: String, val isFinal: Boolean) : SpeechRecognitionState()
    data class Error(val message: String, val code: Int) : SpeechRecognitionState()
}

/**
 * 语音识别结果
 */
data class SpeechResult(
    val text: String,
    val confidence: Float,
    val isFinal: Boolean,
    val alternatives: List<String> = emptyList()
)

/**
 * 语音识别配置
 */
data class SpeechRecognitionConfig(
    val language: String = "zh-CN",
    val maxResults: Int = 5,
    val partialResults: Boolean = true,
    val continuousMode: Boolean = false
)

/**
 * 语音识别器接口
 * 抽象不同的语音识别引擎
 */
interface SpeechRecognizer {
    /**
     * 识别器名称
     */
    val name: String

    /**
     * 当前状态
     */
    val state: StateFlow<SpeechRecognitionState>

    /**
     * 是否可用
     */
    suspend fun isAvailable(context: Context): Boolean

    /**
     * 开始识别
     */
    fun startListening(config: SpeechRecognitionConfig = SpeechRecognitionConfig())

    /**
     * 停止识别
     */
    fun stopListening()

    /**
     * 取消识别
     */
    fun cancel()

    /**
     * 释放资源
     */
    fun destroy()

    /**
     * 识别结果流
     */
    fun resultFlow(): Flow<SpeechResult>
}
