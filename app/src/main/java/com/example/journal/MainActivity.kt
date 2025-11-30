package com.example.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.journal.ui.theme.JournalTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalTheme {
                Navigation(this@MainActivity)
            }
        }
    }
}

@Composable
fun Navigation(activity: ComponentActivity) {
    val navController = rememberNavController()
    val database = remember { AppDatabase.getDatabase(activity) }
    val noteDao = remember { database.noteDao() }
    
    // 创建语音识别辅助类
    val speechRecognitionHelper = remember {
        SpeechRecognitionHelper(
            activity = activity,
            onResult = { text ->
                // 保存语音识别结果到数据库
                if (text != null && text.isNotBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val note = Note(
                            content = text,
                            timestamp = System.currentTimeMillis()
                        )
                        noteDao.insertNote(note)
                    }
                }
            },
            onError = { error ->
                // TODO: 显示错误信息
                // 这里可以添加错误提示的逻辑
            }
        )
    }

    val mainScreenRoute = stringResource(R.string.main_screen_route)
    val settingsScreenRoute = stringResource(R.string.settings_screen_route)

    NavHost(
        navController = navController,
        startDestination = mainScreenRoute
    ) {
        composable(mainScreenRoute) {
            MainScreen(
                navController = navController,
                noteDao = noteDao,
                context = activity,
                onStartSpeechRecognition = { speechRecognitionHelper.startRecognition() }
            )
        }
        composable(settingsScreenRoute) {
            SettingsScreen(navController = navController)
        }
    }
}