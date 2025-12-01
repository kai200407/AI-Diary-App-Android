package com.example.journal
import kotlin.OptIn
//import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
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

// 2. 声明使用 Material3 和 Text 的实验性 API
@OptIn(ExperimentalMaterial3Api::class, ExperimentalTextApi::class)
@Composable
fun MoodTrendScreen(
    navController: NavController,
    diaryDao: DiaryDao,
    recentLimit: Int = 7
) {
    val recentDiaries by diaryDao.getRecentDiaries(recentLimit).collectAsState(initial = emptyList())

    val sortedDiaries = recentDiaries
        .filter { it.moodScore != null }
        .sortedBy { it.date }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "情绪趋势") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        // 【关键修复2】使用正确的图标路径 Icons.AutoMirrored.Filled.ArrowBack
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (sortedDiaries.isEmpty()) {
                Text(
                    text = "最近还没有带有情绪分析的日记。\n先去生成几篇日记试试吧～",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                MoodChart(diaries = sortedDiaries)
            }
        }
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun MoodChart(diaries: List<Diary>) {
    val textMeasurer = rememberTextMeasurer()
    val dateFormatter = SimpleDateFormat("MM-dd", Locale.getDefault())

    Column {
        val maxScore = 2f
        val minScore = -2f
        val range = (maxScore - minScore).coerceAtLeast(1f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val width = size.width
            val height = size.height
            val stepX = if (diaries.size > 1) width / (diaries.size - 1) else 0f

            val zeroY = height * (1 - (0f - minScore) / range)
            drawLine(
                color = Color.LightGray,
                start = Offset(0f, zeroY),
                end = Offset(width, zeroY),
                strokeWidth = 2f
            )

            drawDataPointsAndLines(diaries, stepX, height, minScore, range, textMeasurer, dateFormatter)
        }
    }
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawDataPointsAndLines(
    diaries: List<Diary>,
    stepX: Float,
    height: Float,
    minScore: Float,
    range: Float,
    textMeasurer: TextMeasurer,
    dateFormatter: SimpleDateFormat
) {
    val width = size.width
    diaries.forEachIndexed { index, diary ->
        val score = diary.moodScore?.toFloat() ?: 0f
        val x = if (diaries.size == 1) width / 2f else stepX * index
        val y = height * (1 - (score - minScore) / range)

        if (index > 0) {
            val prev = diaries[index - 1]
            val prevScore = prev.moodScore?.toFloat() ?: 0f
            val px = if (diaries.size == 1) width / 2f else stepX * (index - 1)
            val py = height * (1 - (prevScore - minScore) / range)

            drawLine(
                color = Color.Blue,
                start = Offset(px, py),
                end = Offset(x, y),
                strokeWidth = 4f
            )
        }

        drawCircle(
            color = Color.Blue,
            radius = 8f,
            center = Offset(x, y)
        )

        val dateLabel = dateFormatter.format(Date(diary.date))
        drawText(
            textMeasurer = textMeasurer,
            text = dateLabel,
            topLeft = Offset(x - 20.dp.toPx(), y + 10.dp.toPx())
        )

        val moodLabel = diary.moodLabel ?: "-"
        drawText(
            textMeasurer = textMeasurer,
            text = moodLabel,
            topLeft = Offset(x - 10.dp.toPx(), y - 20.dp.toPx())
        )
    }
}

// --- Preview ---

class FakeMoodDiaryDao : DiaryDao {
    private val now = System.currentTimeMillis()
    private val diaries = listOf(
        Diary(id = 1, date = now - 6 * 86400000, content = "D1", createdAt = now, moodLabel = "平静", moodScore = 0, todoRaw = null),
        Diary(id = 2, date = now - 5 * 86400000, content = "D2", createdAt = now, moodLabel = "开心", moodScore = 2, todoRaw = null),
        Diary(id = 3, date = now - 4 * 86400000, content = "D3", createdAt = now, moodLabel = "紧张", moodScore = -1, todoRaw = null),
        Diary(id = 4, date = now - 3 * 86400000, content = "D4", createdAt = now, moodLabel = "焦虑", moodScore = -2, todoRaw = null),
        Diary(id = 5, date = now - 2 * 86400000, content = "D5", createdAt = now, moodLabel = "平静", moodScore = 0, todoRaw = null),
        Diary(id = 6, date = now - 1 * 86400000, content = "D6", createdAt = now, moodLabel = "愉悦", moodScore = 1, todoRaw = null),
        Diary(id = 7, date = now, content = "D7", createdAt = now, moodLabel = "开心", moodScore = 2, todoRaw = null)
    )
    override suspend fun insertDiary(diary: Diary): Long = 1L
    override fun getDiaryByDate(date: Long): Flow<Diary?> = flowOf(null)
    override suspend fun deleteDiaryByDate(date: Long) {}
    override fun getAllDiaries(): Flow<List<Diary>> = flowOf(diaries)
    override fun getDiaryById(id: Long): Flow<Diary?> = flowOf(diaries.firstOrNull { it.id == id })
    override fun getRecentDiaries(limit: Int): Flow<List<Diary>> = flowOf(diaries.takeLast(limit))
}

@Preview(showBackground = true)
@Composable
fun MoodTrendScreenPreview() {
    JournalTheme {
        val navController = rememberNavController()
        val fakeDao = FakeMoodDiaryDao()
        MoodTrendScreen(
            navController = navController,
            diaryDao = fakeDao
        )
    }
}
