package com.example.journal.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * 设置管理器 - 使用 SharedPreferences 存储用户设置
 */
object SettingsManager {
    private const val PREFS_NAME = "journal_settings"
    private const val KEY_API_KEY = "api_key"
    private const val KEY_AI_MODEL = "ai_model"
    private const val KEY_REMINDER_ENABLED = "reminder_enabled"
    private const val KEY_REMINDER_HOUR = "reminder_hour"
    private const val KEY_REMINDER_MINUTE = "reminder_minute"
    private const val KEY_LANGUAGE = "language"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // API Key
    fun getApiKey(context: Context): String {
        return getPrefs(context).getString(KEY_API_KEY, "") ?: ""
    }

    fun saveApiKey(context: Context, key: String) {
        getPrefs(context).edit { putString(KEY_API_KEY, key) }
    }

    // AI Model
    fun getAiModel(context: Context): String {
        return getPrefs(context).getString(KEY_AI_MODEL, "OpenAI") ?: "OpenAI"
    }

    fun saveAiModel(context: Context, model: String) {
        getPrefs(context).edit { putString(KEY_AI_MODEL, model) }
    }

    // Reminder Settings
    fun isReminderEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_REMINDER_ENABLED, false)
    }

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit { putBoolean(KEY_REMINDER_ENABLED, enabled) }
    }

    fun getReminderHour(context: Context): Int {
        return getPrefs(context).getInt(KEY_REMINDER_HOUR, 21) // 默认晚上9点
    }

    fun getReminderMinute(context: Context): Int {
        return getPrefs(context).getInt(KEY_REMINDER_MINUTE, 0)
    }

    fun saveReminderTime(context: Context, hour: Int, minute: Int) {
        getPrefs(context).edit {
            putInt(KEY_REMINDER_HOUR, hour)
            putInt(KEY_REMINDER_MINUTE, minute)
        }
    }

    // Language
    fun getLanguage(context: Context): String {
        return getPrefs(context).getString(KEY_LANGUAGE, "zh") ?: "zh"
    }

    fun saveLanguage(context: Context, language: String) {
        getPrefs(context).edit { putString(KEY_LANGUAGE, language) }
    }
}
