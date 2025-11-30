package com.example.journal

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

/**
 * 语音识别辅助类
 */
class SpeechRecognitionHelper(
    private val activity: ComponentActivity,
    private val onResult: (String?) -> Unit,
    private val onError: (String) -> Unit
) {
    // 权限请求 Launcher
    private val requestPermissionLauncher = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchSpeechRecognition()
        } else {
            onError("需要录音权限才能使用语音识别功能")
        }
    }

    // 语音识别结果 Launcher
    private val speechRecognitionLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.get(0)
            onResult(spokenText)
        } else {
            onError("语音识别失败或已取消")
        }
    }

    /**
     * 检查并请求权限，然后启动语音识别
     */
    fun startRecognition() {
        // 检查设备是否支持语音识别
        if (!SpeechRecognizer.isRecognitionAvailable(activity)) {
            onError("设备不支持语音识别")
            return
        }

        // 检查权限
        when {
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchSpeechRecognition()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    /**
     * 启动语音识别
     */
    private fun launchSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN") // 使用中文
            putExtra(RecognizerIntent.EXTRA_PROMPT, "请说话...")
        }

        try {
            speechRecognitionLauncher.launch(intent)
        } catch (e: Exception) {
            onError("无法启动语音识别: ${e.message}")
        }
    }
}

