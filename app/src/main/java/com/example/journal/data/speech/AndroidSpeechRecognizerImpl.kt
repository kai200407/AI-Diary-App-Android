package com.example.journal.data.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer as AndroidSpeechRecognizer
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Android 原生语音识别实现
 * 使用 Android 系统的 SpeechRecognizer
 */
class AndroidSpeechRecognizerImpl(
    private val context: Context
) : SpeechRecognizer {

    override val name: String = "Android Speech"

    private val _state = MutableStateFlow<SpeechRecognitionState>(SpeechRecognitionState.Idle)
    override val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()

    private var speechRecognizer: AndroidSpeechRecognizer? = null
    private var currentConfig: SpeechRecognitionConfig = SpeechRecognitionConfig()
    private var resultCallback: ((SpeechResult) -> Unit)? = null

    override suspend fun isAvailable(context: Context): Boolean {
        return AndroidSpeechRecognizer.isRecognitionAvailable(context)
    }

    override fun startListening(config: SpeechRecognitionConfig) {
        currentConfig = config

        // 释放旧的识别器
        speechRecognizer?.destroy()

        // 创建新的识别器
        speechRecognizer = AndroidSpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(createListener())
        }

        // 创建识别意图
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, config.language)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, config.maxResults)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, config.partialResults)
        }

        _state.value = SpeechRecognitionState.Listening
        speechRecognizer?.startListening(intent)
    }

    override fun stopListening() {
        speechRecognizer?.stopListening()
    }

    override fun cancel() {
        speechRecognizer?.cancel()
        _state.value = SpeechRecognitionState.Idle
    }

    override fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        _state.value = SpeechRecognitionState.Idle
    }

    override fun resultFlow(): Flow<SpeechResult> = callbackFlow {
        resultCallback = { result ->
            trySend(result)
        }
        awaitClose {
            resultCallback = null
        }
    }

    private fun createListener() = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.value = SpeechRecognitionState.Listening
        }

        override fun onBeginningOfSpeech() {
            _state.value = SpeechRecognitionState.Listening
        }

        override fun onRmsChanged(rmsdB: Float) {
            // 可用于显示音量指示器
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _state.value = SpeechRecognitionState.Processing
        }

        override fun onError(error: Int) {
            val message = when (error) {
                AndroidSpeechRecognizer.ERROR_AUDIO -> "音频录制错误"
                AndroidSpeechRecognizer.ERROR_CLIENT -> "客户端错误"
                AndroidSpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "权限不足"
                AndroidSpeechRecognizer.ERROR_NETWORK -> "网络错误"
                AndroidSpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "网络超时"
                AndroidSpeechRecognizer.ERROR_NO_MATCH -> "未识别到语音"
                AndroidSpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "识别器繁忙"
                AndroidSpeechRecognizer.ERROR_SERVER -> "服务器错误"
                AndroidSpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "语音输入超时"
                else -> "未知错误"
            }
            _state.value = SpeechRecognitionState.Error(message, error)
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(AndroidSpeechRecognizer.RESULTS_RECOGNITION)
            val confidences = results?.getFloatArray(AndroidSpeechRecognizer.CONFIDENCE_SCORES)

            if (!matches.isNullOrEmpty()) {
                val text = matches[0]
                val confidence = confidences?.getOrNull(0) ?: 1.0f
                val alternatives = matches.drop(1)

                val result = SpeechResult(
                    text = text,
                    confidence = confidence,
                    isFinal = true,
                    alternatives = alternatives
                )

                resultCallback?.invoke(result)
                _state.value = SpeechRecognitionState.Result(text, true)
            } else {
                _state.value = SpeechRecognitionState.Error("未识别到内容", -1)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(AndroidSpeechRecognizer.RESULTS_RECOGNITION)
            if (!matches.isNullOrEmpty()) {
                val text = matches[0]
                val result = SpeechResult(
                    text = text,
                    confidence = 0.5f,
                    isFinal = false
                )
                resultCallback?.invoke(result)
                _state.value = SpeechRecognitionState.Result(text, false)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }
}
