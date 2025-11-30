package com.example.journal

import android.content.Context
import android.content.SharedPreferences

object SettingsManager {
    private const val PREFS_NAME = "journal_settings"
    private const val KEY_API_KEY = "api_key"
    private const val KEY_AI_MODEL = "ai_model"

    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 保存 API Key
     */
    fun saveApiKey(context: Context, apiKey: String) {
        getSharedPreferences(context)
            .edit()
            .putString(KEY_API_KEY, apiKey)
            .apply()
    }

    /**
     * 读取 API Key
     */
    fun getApiKey(context: Context): String {
        return getSharedPreferences(context)
            .getString(KEY_API_KEY, "") ?: ""
    }

    /**
     * 保存所选的 AI 模型名称
     */
    fun saveAiModel(context: Context, aiModel: String) {
        getSharedPreferences(context)
            .edit()
            .putString(KEY_AI_MODEL, aiModel)
            .apply()
    }

    /**
     * 读取所选的 AI 模型名称
     */
    fun getAiModel(context: Context): String {
        return getSharedPreferences(context)
            .getString(KEY_AI_MODEL, "OpenAI") ?: "OpenAI"
    }
}

