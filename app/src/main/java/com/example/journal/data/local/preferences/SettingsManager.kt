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
    private const val KEY_DEFAULT_INPUT_MODE = "default_input_mode"
    private const val KEY_PRIVACY_CHECK_ENABLED = "privacy_check_enabled"
    private const val KEY_CUSTOM_API_BASE_URL = "custom_api_base_url"
    
    // 提示词相关
    private const val KEY_CUSTOM_PROMPT_ENABLED = "custom_prompt_enabled"
    private const val KEY_CUSTOM_PROMPT_CONTENT = "custom_prompt_content"
    private const val KEY_SELECTED_TEMPLATE_ID = "selected_template_id"
    
    // 主题相关
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_ACCENT_COLOR_INDEX = "accent_color_index"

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

    // Default Input Mode (VOICE / TEXT)
    fun getDefaultInputMode(context: Context): String {
        return getPrefs(context).getString(KEY_DEFAULT_INPUT_MODE, "VOICE") ?: "VOICE"
    }

    fun saveDefaultInputMode(context: Context, mode: String) {
        getPrefs(context).edit { putString(KEY_DEFAULT_INPUT_MODE, mode) }
    }

    // Privacy Check Enabled
    fun isPrivacyCheckEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_PRIVACY_CHECK_ENABLED, true) // 默认开启
    }

    fun setPrivacyCheckEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit { putBoolean(KEY_PRIVACY_CHECK_ENABLED, enabled) }
    }

    // Custom API Base URL (for local/private models)
    fun getCustomApiBaseUrl(context: Context): String {
        return getPrefs(context).getString(KEY_CUSTOM_API_BASE_URL, "") ?: ""
    }

    fun saveCustomApiBaseUrl(context: Context, url: String) {
        getPrefs(context).edit { putString(KEY_CUSTOM_API_BASE_URL, url) }
    }

    // ==================== 自定义提示词配置 ====================

    /**
     * 是否启用自定义提示词
     */
    fun isCustomPromptEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_CUSTOM_PROMPT_ENABLED, false)
    }

    fun setCustomPromptEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit { putBoolean(KEY_CUSTOM_PROMPT_ENABLED, enabled) }
    }

    /**
     * 获取自定义提示词内容
     */
    fun getCustomPromptContent(context: Context): String {
        return getPrefs(context).getString(KEY_CUSTOM_PROMPT_CONTENT, "") ?: ""
    }

    fun saveCustomPromptContent(context: Context, content: String) {
        getPrefs(context).edit { putString(KEY_CUSTOM_PROMPT_CONTENT, content) }
    }

    /**
     * 获取选中的内置模板 ID
     */
    fun getSelectedTemplateId(context: Context): String {
        return getPrefs(context).getString(KEY_SELECTED_TEMPLATE_ID, "diary_simple") ?: "diary_simple"
    }

    fun saveSelectedTemplateId(context: Context, templateId: String) {
        getPrefs(context).edit { putString(KEY_SELECTED_TEMPLATE_ID, templateId) }
    }

    // ==================== 主题配置 ====================

    /**
     * 获取主题模式 ("system", "light", "dark")
     */
    fun getThemeMode(context: Context): String {
        return getPrefs(context).getString(KEY_THEME_MODE, "system") ?: "system"
    }

    fun saveThemeMode(context: Context, mode: String) {
        getPrefs(context).edit { putString(KEY_THEME_MODE, mode) }
    }

    /**
     * 获取强调色索引
     */
    fun getAccentColorIndex(context: Context): Int {
        return getPrefs(context).getInt(KEY_ACCENT_COLOR_INDEX, 0)
    }

    fun saveAccentColorIndex(context: Context, index: Int) {
        getPrefs(context).edit { putInt(KEY_ACCENT_COLOR_INDEX, index) }
    }
}


