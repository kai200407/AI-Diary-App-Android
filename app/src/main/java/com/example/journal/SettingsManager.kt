package com.example.journal

import android.content.Context
import android.content.SharedPreferences

/**
 * 设置管理器
 * 使用 SharedPreferences 在本地持久化保存用户的偏好设置，例如 API 密钥和所选的 AI 模型。
 *
 * `object` 声明使其成为一个单例，可以方便地在应用的任何地方通过 `SettingsManager.method()` 的形式直接调用，
 * 无需创建实例。
 */
object SettingsManager {

    // SharedPreferences 文件名
    private const val PREFS_NAME = "journal_settings"

    // Key 定义
    private const val KEY_API_KEY = "api_key"
    private const val KEY_AI_MODEL = "ai_model"

    // 获取 SharedPreferences 实例
    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 保存 API Key
     *
     * @param context 上下文
     * @param apiKey  要保存的 API 密钥
     */
    fun saveApiKey(context: Context, apiKey: String) {
        getPreferences(context).edit().putString(KEY_API_KEY, apiKey).apply()
    }

    /**
     * 获取已保存的 API Key
     *
     * @param context 上下文
     * @return API 密钥，如果未保存则返回空字符串
     */
    fun getApiKey(context: Context): String {
        return getPreferences(context).getString(KEY_API_KEY, "") ?: ""
    }

    /**
     * 保存 AI 模型名称
     *
     * @param context 上下文
     * @param model   要保存的模型名称 (例如, "OpenAI", "DeepSeek")
     */
    fun saveAiModel(context: Context, model: String) {
        getPreferences(context).edit().putString(KEY_AI_MODEL, model).apply()
    }

    /**
     * 获取已保存的 AI 模型名称
     *
     * @param context 上下文
     * @return AI 模型名称，如果未保存则返回 "OpenAI" 作为默认值
     */
    fun getAiModel(context: Context): String {
        return getPreferences(context).getString(KEY_AI_MODEL, "OpenAI") ?: "OpenAI"
    }
}
