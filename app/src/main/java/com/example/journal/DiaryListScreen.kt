package com.example.journal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.journal.ui.theme.JournalTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 日记列表页
 *
 * - 按 date 降序展示所有日记，date 相同的按 createdAt 降序。
 * - 点击某一条日记进入详情页。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryListScreen(
    navController: NavController,
    diaryDao: DiaryDao
) {
    val allDiaries by diaryDao.getAllDiaries().collectAsState(initial = emptyList())

    val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "AI 日记") },
                actions = {
                    // 情绪趋势页
                    IconButton(onClick = { navController.navigate("moodTrend") }) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "情绪趋势"
                        )
                    }
                    // 跳转到今天记录页
                    IconButton(onClick = { navController.navigate("today") }) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = "今天记录"
                        )
                    }
                    // 设置页
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "设置"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (allDiaries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text(
                    text = "还没有生成任何日记。\n先去“今天记录”页面记录一些想法吧～",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(allDiaries) { diary ->
                    val dateText = dateFormatter.format(Date(diary.date))
                    val timeText = timeFormatter.format(Date(diary.createdAt))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                navController.navigate("diaryDetail/${diary.id}")
                            }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "生成于 $timeText",
                                style = MaterialTheme.typography.labelSmall
                            )
                            // 情绪标签（如果有）
                            if (diary.moodLabel != null && diary.moodScore != null) {
                                Text(
                                    text = "情绪：${diary.moodLabel}（${diary.moodScore}）",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            Text(
                                text = diary.content,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 简单的 Fake 实现用于 Preview
class FakeDiaryListDao : DiaryDao {
    private val diaries = listOf(
        Diary(
            id = 1,
            date = System.currentTimeMillis(),
            content = "今天完成了 AI 日记 App 的核心功能，感觉非常充实。",
            createdAt = System.currentTimeMillis(),
            moodLabel = "充实",
            moodScore = 2,
            todoRaw = "- [ ] 学习新知识"
        ),
        Diary(
            id = 2,
            date = System.currentTimeMillis() - 24 * 60 * 60 * 1000,
            content = "昨天尝试用语音记录一些碎片想法，体验还不错。",
            createdAt = System.currentTimeMillis() - 23 * 60 * 60 * 1000,
            moodLabel = "不错",
            moodScore = 1,
            todoRaw = null
        )
    )

    override suspend fun insertDiary(diary: Diary): Long = 1L
    override fun getDiaryByDate(date: Long): Flow<Diary?> = flowOf(null)
    override suspend fun deleteDiaryByDate(date: Long) {}
    override fun getAllDiaries(): Flow<List<Diary>> = flowOf(diaries)
    override fun getDiaryById(id: Long): Flow<Diary?> = flowOf(diaries.firstOrNull { it.id == id })
    override fun getRecentDiaries(limit: Int): Flow<List<Diary>> = flowOf(diaries.take(limit))
}

@Preview(showBackground = true)
@Composable
fun DiaryListScreenPreview() {
    JournalTheme {
        val navController = rememberNavController()
        val fakeDao = FakeDiaryListDao()
        DiaryListScreen(
            navController = navController,
            diaryDao = fakeDao
        )
    }
}
