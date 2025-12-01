package com.example.journal.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SageGreen80,
    onPrimary = SageGreenDark,
    primaryContainer = SageGreenDark,
    onPrimaryContainer = SageGreen80,
    secondary = WarmSand80,
    onSecondary = WarmSand40,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurface
)

private val LightColorScheme = lightColorScheme(
    primary = SageGreen40,
    onPrimary = SoftCream,
    primaryContainer = SageGreen80,
    onPrimaryContainer = SageGreenDark,
    secondary = WarmSand40,
    onSecondary = SoftCream,
    tertiary = WarmSand40,
    background = SoftCream,
    surface = SurfaceCream,
    surfaceVariant = SageGreen80.copy(alpha = 0.3f), // 淡淡的装饰色
    onSurface = SageGreenDark,
    onBackground = SageGreenDark
)

@Composable
fun JournalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // 既然我们想要特定的治愈风格，建议默认关闭 dynamicColor，
    // 除非用户强制想要系统的颜色。这里为了效果，我先设为 false
    // (或者你可以保留 true，但为了保证效果一致性，推荐 false)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
