package com.example.journal.util

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.journal.data.local.preferences.SettingsManager

/**
 * 主题模式
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

/**
 * 预设强调色
 */
data class AccentColorOption(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color
)

/**
 * 主题管理器
 */
object ThemeManager {
    
    // 预设的强调色方案
    val accentColors = listOf(
        AccentColorOption(
            name = "默认蓝",
            primary = Color(0xFF6200EE),
            secondary = Color(0xFF03DAC6),
            tertiary = Color(0xFF3700B3)
        ),
        AccentColorOption(
            name = "活力橙",
            primary = Color(0xFFFF5722),
            secondary = Color(0xFFFF9800),
            tertiary = Color(0xFFE64A19)
        ),
        AccentColorOption(
            name = "清新绿",
            primary = Color(0xFF4CAF50),
            secondary = Color(0xFF8BC34A),
            tertiary = Color(0xFF388E3C)
        ),
        AccentColorOption(
            name = "优雅紫",
            primary = Color(0xFF9C27B0),
            secondary = Color(0xFFE1BEE7),
            tertiary = Color(0xFF7B1FA2)
        ),
        AccentColorOption(
            name = "沉稳灰",
            primary = Color(0xFF607D8B),
            secondary = Color(0xFF90A4AE),
            tertiary = Color(0xFF455A64)
        ),
        AccentColorOption(
            name = "热情红",
            primary = Color(0xFFE91E63),
            secondary = Color(0xFFF48FB1),
            tertiary = Color(0xFFC2185B)
        )
    )
    
    /**
     * 获取当前主题模式
     */
    fun getThemeMode(context: Context): ThemeMode {
        return when (SettingsManager.getThemeMode(context)) {
            "light" -> ThemeMode.LIGHT
            "dark" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }
    
    /**
     * 保存主题模式
     */
    fun saveThemeMode(context: Context, mode: ThemeMode) {
        val modeStr = when (mode) {
            ThemeMode.SYSTEM -> "system"
            ThemeMode.LIGHT -> "light"
            ThemeMode.DARK -> "dark"
        }
        SettingsManager.saveThemeMode(context, modeStr)
    }
    
    /**
     * 获取当前强调色
     */
    fun getAccentColor(context: Context): AccentColorOption {
        val index = SettingsManager.getAccentColorIndex(context)
        return accentColors.getOrElse(index) { accentColors[0] }
    }
    
    /**
     * 保存强调色
     */
    fun saveAccentColor(context: Context, index: Int) {
        if (index in accentColors.indices) {
            SettingsManager.saveAccentColorIndex(context, index)
        }
    }
}
