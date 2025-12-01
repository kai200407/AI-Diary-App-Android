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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    noteDao: NoteDao,
    diaryDao: DiaryDao, // 新增参数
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

    // 观察数据
    val todayNotes by noteDao.getTodayNotes(startOfDay).collectAsState(initial = emptyList())
    val todayDiary by diaryDao.getDiaryByDate(startOfDay).collectAsState(initial = null)

    var showDialog by remember { mutableStateOf(false) }
    var currentGeneratedContent by remember { mutableStateOf("") } // 用于 Dialog 展示的内容
    var isLoading by remember { mutableStateOf(false) }

    val llmManager = remember { LlmManager(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "AI 日记") },
                actions = {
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
            // 列表区域：包含“今日生成的日记”和“碎片笔记列表”
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // 1. 如果今天已经生成了日记，显示在最上方
                if (todayDiary != null) {
                    item {
                        Text(
                            text = "✨ 今日 AI 日记",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = todayDiary!!.content,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "生成于: ${java.text.SimpleDateFormat("HH:mm").format(todayDiary!!.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Divider(modifier = Modifier.padding(bottom = 16.dp))
                    }
                }

                // 2. 碎片笔记列表
                item {
                    Text(
                        text = "📝 碎片想法",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (todayNotes.isEmpty()) {
                    item {
                        Text(
                            text = "还没有记录，快去说两句吧...",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            color = Color.Gray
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
                    modifier = Modifier.weight(1f).height(56.dp)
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
                                val result = llmManager.generateDiary(notesContent)

                                if (result.startsWith("错误：") || result.startsWith("生成日记时出错：")) {
                                    Toast.makeText(context, result, Toast.LENGTH_LONG).show()
                                } else {
                                    // 生成成功
                                    currentGeneratedContent = result
                                    
                                    // --- 数据库操作 ---
                                    val newDiary = Diary(
                                        date = startOfDay,
                                        content = result,
                                        createdAt = System.currentTimeMillis()
                                    )
                                    diaryDao.insertDiary(newDiary)

                                    // 显示弹窗
                                    showDialog = true
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "流程出错：${e.message}", Toast.LENGTH_LONG).show()
                                e.printStackTrace()
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                    } else {
                        // 根据是否已有日记显示不同文案
                        Text(text = if (todayDiary == null) "生成今日日记" else "重新生成")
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
                Column(modifier = Modifier.verticalScroll(rememberScrollState())){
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
}

class FakeDiaryDao : DiaryDao {
    override suspend fun insertDiary(diary: Diary): Long = 1L
    override fun getDiaryByDate(date: Long): Flow<Diary?> = flowOf(
        Diary(1, System.currentTimeMillis(), "这是一篇已经生成的预览日记内容...", System.currentTimeMillis())
    )
    override suspend fun deleteDiaryByDate(date: Long) {}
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
