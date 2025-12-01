package com.example.journal

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.journal.ui.theme.JournalTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * 今天记录 / 生成页面
 *
 * 职责：
 * - 展示当天所有碎片 Note（按时间倒序）。
 * - 支持通过语音继续追加 Note。
 * - 使用当天所有 Note 调用 LLM 生成一篇新的 Diary（一天可以多篇，不覆盖旧数据）。
 *
 * 说明：
 * - 日记的集中浏览交给 DiaryListScreen；这里不再尝试只展示“唯一一篇今日日记”。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    noteDao: NoteDao,
    diaryDao: DiaryDao,
    context: Context,
    onStartSpeechRecognition: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()

    // 计算当天 00:00:00 的时间戳
    val startOfDay = remember {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.timeInMillis
    }

    // 当天碎片笔记
    val todayNotes by noteDao.getTodayNotes(startOfDay).collectAsState(initial = emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var currentGeneratedContent by remember { mutableStateOf("") } // 用于 Dialog 展示的内容
    var isLoading by remember { mutableStateOf(false) }

    val llmManager = remember { LlmManager(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "今天 · 记录") },
                actions = {
                    // 跳转到日记列表页
                    IconButton(onClick = { navController.navigate("diaryList") }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = "查看日记列表"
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 当天碎片笔记列表
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                item {
                    Text(
                        text = "📝 今日碎片想法",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (todayNotes.isEmpty()) {
                    item {
                        Text(
                            text = "还没有记录，快去说两句吧...",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                } else {
                    items(todayNotes) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }

            // 底部按钮区域
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { onStartSpeechRecognition() },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(text = "记录新想法")
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = {
                        if (todayNotes.isEmpty()) {
                            Toast.makeText(context, "请先记录一些笔记再生成日记", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isLoading = true
                        coroutineScope.launch {
                            try {
                                val notesContent = todayNotes.map { it.content }
                                val result = llmManager.generateDiaryWithTodo(notesContent)

                                // 生成成功
                                currentGeneratedContent = result.content

                                // --- 数据库操作 ---
                                val newDiary = Diary(
                                    date = startOfDay,
                                    content = result.content,
                                    createdAt = System.currentTimeMillis(),
                                    todoRaw = if (result.todoList.isEmpty()) null
                                    else result.todoList.joinToString("\n"),
                                    moodLabel = result.moodLabel,
                                    moodScore = result.moodScore
                                )
                                val diaryId = diaryDao.insertDiary(newDiary)

                                // 可选：将当天参与生成的 Notes 关联到最新日记上
                                todayNotes.forEach { note ->
                                    noteDao.updateNote(note.copy(diaryId = diaryId))
                                }

                                // 显示弹窗
                                showDialog = true
                            } catch (e: IllegalStateException) {
                                // 多为 API Key 未配置等业务错误
                                Toast.makeText(context, e.message ?: "生成日记失败", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "流程出错：${e.message}", Toast.LENGTH_LONG).show()
                                e.printStackTrace()
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                    } else {
                        Text(text = "生成今日日记")
                    }
                }
            }
        }
    }

    // 弹窗展示（主要用于生成后的即时反馈）
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(text = "日记已生成并保存") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = currentGeneratedContent,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("太棒了")
                }
            }
        )
    }
}

// --- Preview 相关的 Mock 类 ---

class FakeNoteDao : NoteDao {
    private val notes = listOf(
        Note(id = 1, content = "预览笔记1", timestamp = System.currentTimeMillis(), diaryId = null),
        Note(id = 2, content = "预览笔记2", timestamp = System.currentTimeMillis(), diaryId = null)
    )

    override suspend fun insertNote(note: Note) {}
    override suspend fun updateNote(note: Note) {}
    override fun getTodayNotes(startOfDay: Long): Flow<List<Note>> = flowOf(notes)
    override fun getNotesByDiaryId(diaryId: Long): Flow<List<Note>> = flowOf(emptyList())
}

class FakeDiaryDao : DiaryDao {
    private val diaries = listOf(
        Diary(
            id = 1,
            date = System.currentTimeMillis(),
            content = "这是一篇已经生成的预览日记内容...",
            createdAt = System.currentTimeMillis(),
            moodLabel = "中性",
            moodScore = 0,
            todoRaw = null
        )
    )

    override suspend fun insertDiary(diary: Diary): Long = 1L
    override fun getDiaryByDate(date: Long): Flow<Diary?> = flowOf(diaries.firstOrNull())
    override suspend fun deleteDiaryByDate(date: Long) {}
    override fun getAllDiaries(): Flow<List<Diary>> = flowOf(diaries)
    override fun getDiaryById(id: Long): Flow<Diary?> = flowOf(diaries.firstOrNull { it.id == id })
    override fun getRecentDiaries(limit: Int): Flow<List<Diary>> = flowOf(diaries.take(limit))
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    JournalTheme {
        val fakeNoteDao = remember { FakeNoteDao() }
        val fakeDiaryDao = remember { FakeDiaryDao() }
        val navController = rememberNavController()
        val context = LocalContext.current

        MainScreen(
            navController = navController,
            noteDao = fakeNoteDao,
            diaryDao = fakeDiaryDao,
            context = context,
            onStartSpeechRecognition = {}
        )
    }
}
