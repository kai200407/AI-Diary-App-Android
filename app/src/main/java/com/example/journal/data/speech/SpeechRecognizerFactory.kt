package com.example.journal.data.speech

import android.content.Context

/**
 * 语音识别工厂
 * 根据配置和可用性选择合适的语音识别引擎
 */
object SpeechRecognizerFactory {

    /**
     * 语音识别引擎类型
     */
    enum class EngineType {
        ANDROID_NATIVE,
        // 未来可扩展：
        // BAIDU,
        // IFLYTEK,
        // TENCENT
    }

    /**
     * 创建语音识别器
     */
    fun create(
        context: Context,
        engineType: EngineType = EngineType.ANDROID_NATIVE
    ): SpeechRecognizer {
        return when (engineType) {
            EngineType.ANDROID_NATIVE -> AndroidSpeechRecognizerImpl(context)
        }
    }

    /**
     * 获取默认的语音识别器
     * 自动选择最佳可用引擎
     */
    fun createDefault(context: Context): SpeechRecognizer {
        // 目前只有 Android 原生实现
        // 未来可以根据设备和网络状态选择最佳引擎
        return create(context, EngineType.ANDROID_NATIVE)
    }

    /**
     * 获取所有可用的引擎类型
     */
    suspend fun getAvailableEngines(context: Context): List<EngineType> {
        val available = mutableListOf<EngineType>()

        // 检查 Android 原生引擎
        if (android.speech.SpeechRecognizer.isRecognitionAvailable(context)) {
            available.add(EngineType.ANDROID_NATIVE)
        }

        return available
    }
}

/**
 * 语音识别管理器
 * 管理语音识别的生命周期和状态
 */
class SpeechRecognitionManager(
    private val context: Context
) {
    private var recognizer: SpeechRecognizer? = null

    /**
     * 获取当前识别器
     */
    fun getRecognizer(): SpeechRecognizer {
        if (recognizer == null) {
            recognizer = SpeechRecognizerFactory.createDefault(context)
        }
        return recognizer!!
    }

    /**
     * 切换识别引擎
     */
    fun switchEngine(engineType: SpeechRecognizerFactory.EngineType) {
        recognizer?.destroy()
        recognizer = SpeechRecognizerFactory.create(context, engineType)
    }

    /**
     * 释放资源
     */
    fun release() {
        recognizer?.destroy()
        recognizer = null
    }
}
