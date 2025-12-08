package com.example.journal.presentation.screen.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.journal.data.local.preferences.SettingsManager
import com.example.journal.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * SettingsScreen 的 ViewModel
 */
class SettingsViewModel(
    private val context: Context
) : ViewModel() {

    private val _apiKey = MutableStateFlow(SettingsManager.getApiKey(context))
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _selectedProvider = MutableStateFlow(SettingsManager.getAiModel(context).ifEmpty { "OpenAI" })
    val selectedProvider: StateFlow<String> = _selectedProvider.asStateFlow()

    private val _reminderEnabled = MutableStateFlow(SettingsManager.isReminderEnabled(context))
    val reminderEnabled: StateFlow<Boolean> = _reminderEnabled.asStateFlow()

    private val _reminderHour = MutableStateFlow(SettingsManager.getReminderHour(context))
    val reminderHour: StateFlow<Int> = _reminderHour.asStateFlow()

    private val _reminderMinute = MutableStateFlow(SettingsManager.getReminderMinute(context))
    val reminderMinute: StateFlow<Int> = _reminderMinute.asStateFlow()

    private val _language = MutableStateFlow(SettingsManager.getLanguage(context))
    val language: StateFlow<String> = _language.asStateFlow()

    val providers: List<String> = Constants.AI_PROVIDERS

    fun updateApiKey(key: String) {
        _apiKey.value = key
        SettingsManager.saveApiKey(context, key)
    }

    fun updateProvider(provider: String) {
        _selectedProvider.value = provider
        SettingsManager.saveAiModel(context, provider)
    }

    fun updateReminderEnabled(enabled: Boolean) {
        _reminderEnabled.value = enabled
        SettingsManager.setReminderEnabled(context, enabled)
    }

    fun updateReminderTime(hour: Int, minute: Int) {
        _reminderHour.value = hour
        _reminderMinute.value = minute
        SettingsManager.saveReminderTime(context, hour, minute)
    }

    fun updateLanguage(language: String) {
        _language.value = language
        SettingsManager.saveLanguage(context, language)
    }

    /**
     * ViewModel Factory
     */
    class Factory(
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                return SettingsViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
