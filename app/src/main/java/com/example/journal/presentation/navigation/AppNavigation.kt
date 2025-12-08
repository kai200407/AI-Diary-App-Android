package com.example.journal.presentation.navigation

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.journal.data.local.database.AppDatabase
import com.example.journal.data.local.database.entity.Note
import com.example.journal.presentation.screen.diary.DiaryDetailScreen
import com.example.journal.presentation.screen.diary.DiaryListScreen
import com.example.journal.presentation.screen.main.MainScreen
import com.example.journal.presentation.screen.mood.MoodTrendScreen
import com.example.journal.presentation.screen.note.NoteHistoryScreen
import com.example.journal.presentation.screen.settings.SettingsScreen
import com.example.journal.presentation.screen.todo.TodoScreen
import com.example.journal.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 全局导航入口
 *
 * 路由说明：
 * - "diaryList"：日记列表页（默认入口）
 * - "today"：今天记录/生成页面
 * - "diaryDetail/{diaryId}"：日记详情页
 * - "moodTrend"：情绪趋势页
 * - "settings"：设置页
 * - "noteHistory"：想法历史页
 */
@Composable
fun AppNavigation(activity: ComponentActivity) {
    val navController = rememberNavController()
    val database = remember { AppDatabase.getDatabase(activity) }
    val noteDao = remember { database.noteDao() }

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
        startDestination = Constants.Routes.DIARY_LIST
    ) {
        // 日记列表页
        composable(Constants.Routes.DIARY_LIST) {
            DiaryListScreen(navController = navController)
        }

        // 今天记录 / 生成页面
        composable(Constants.Routes.TODAY) {
            MainScreen(
                navController = navController,
                context = activity,
                onStartSpeechRecognition = onStartSpeechRecognition
            )
        }

        // 日记详情页
        composable(
            route = Constants.Routes.DIARY_DETAIL,
            arguments = listOf(
                navArgument("diaryId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val diaryId = backStackEntry.arguments?.getLong("diaryId") ?: return@composable

            DiaryDetailScreen(
                navController = navController,
                diaryId = diaryId
            )
        }

        // 情绪趋势页
        composable(Constants.Routes.MOOD_TREND) {
            MoodTrendScreen(navController = navController)
        }

        // 设置页
        composable(Constants.Routes.SETTINGS) {
            SettingsScreen(navController = navController)
        }

        // 想法历史页
        composable(Constants.Routes.NOTE_HISTORY) {
            NoteHistoryScreen(navController = navController)
        }

        // 待办事项页
        composable(Constants.Routes.TODO_LIST) {
            TodoScreen(navController = navController)
        }
    }
}

