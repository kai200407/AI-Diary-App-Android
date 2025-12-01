package com.example.journal

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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

/**
 * 全局导航入口
 *
     * 路由说明：
     * - "diaryList"：日记列表页（默认入口）
     * - "today"：今天记录/生成页面（原 MainScreen）
     * - "diaryDetail/{diaryId}"：日记详情页
     * - "moodTrend"：情绪趋势页
     * - "settings"：设置页
 */
@Composable
fun Navigation(activity: ComponentActivity) {
    val navController = rememberNavController()
    val database = remember { AppDatabase.getDatabase(activity) }
    val noteDao = remember { database.noteDao() }
    val diaryDao = remember { database.diaryDao() }

    // 语音识别结果回调：将识别出的文本存为 Note
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data: Intent? = result.data
                val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spokenText = results?.firstOrNull()

                if (!spokenText.isNullOrBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val note = Note(
                            content = spokenText,
                            timestamp = System.currentTimeMillis()
                        )
                        noteDao.insertNote(note)
                    }
                }
            }
        }
    )

    // 启动语音识别 Intent
    val launchSpeechRecognizer = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "请开始说话...")
            // 指定语言为中文
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "zh-CN")
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(activity, "您的设备不支持语音识别", Toast.LENGTH_SHORT).show()
        }
    }

    // 录音权限请求
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                launchSpeechRecognizer()
            } else {
                Toast.makeText(activity, "录音权限是使用语音记录功能的必要条件", Toast.LENGTH_SHORT).show()
            }
        }
    )

    // 对外暴露的语音识别启动入口
    val onStartSpeechRecognition = {
        when (PackageManager.PERMISSION_GRANTED) {
            ContextCompat.checkSelfPermission(activity, Manifest.permission.RECORD_AUDIO) -> {
                launchSpeechRecognizer()
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "diaryList"
    ) {
        // 日记列表页
        composable("diaryList") {
            DiaryListScreen(
                navController = navController,
                diaryDao = diaryDao
            )
        }

        // 今天记录 / 生成页面
        composable("today") {
            MainScreen(
                navController = navController,
                noteDao = noteDao,
                diaryDao = diaryDao,
                context = activity,
                onStartSpeechRecognition = onStartSpeechRecognition
            )
        }

        // 日记详情页
        composable(
            route = "diaryDetail/{diaryId}",
            arguments = listOf(
                navArgument("diaryId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val diaryId = backStackEntry.arguments?.getLong("diaryId") ?: return@composable

            DiaryDetailScreen(
                navController = navController,
                diaryId = diaryId,
                diaryDao = diaryDao,
                noteDao = noteDao
            )
        }

        // 情绪趋势页
        composable("moodTrend") {
            MoodTrendScreen(
                navController = navController,
                diaryDao = diaryDao
            )
        }

        // 设置页
        composable("settings") {
            SettingsScreen(navController = navController)
        }
    }
}
