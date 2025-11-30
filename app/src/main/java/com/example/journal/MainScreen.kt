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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar // 【修改点1】改为 TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    noteDao: NoteDao,
    context: Context,
    onStartSpeechRecognition: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()

    val startOfDay = remember {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.timeInMillis
    }

    val todayNotes by noteDao.getTodayNotes(startOfDay).collectAsState(initial = emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var diaryContent by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val llmManager = remember { LlmManager(context) }

    Scaffold(
        topBar = {
            // 【修改点2】使用 TopAppBar 替换 SmallTopAppBar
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                if (todayNotes.isEmpty()) {
                    item {
                        Text(
                            text = "笔记列表将显示在这里...",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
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
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                val notesContent = todayNotes.map { it.content }
                                val result = llmManager.generateDiary(notesContent)
                                if (result.startsWith("错误：") || result.startsWith("生成日记时出错：")) {
                                    Toast.makeText(context, result, Toast.LENGTH_LONG).show()
                                } else {
                                    diaryContent = result
                                    showDialog = true
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "生成日记时出错：${e.message}", Toast.LENGTH_LONG).show()
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.width(20.dp).height(20.dp))
                    } else {
                        Text(text = "生成今日日记")
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(text = "今日日记") },
            text = {
                Text(
                    text = diaryContent,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("关闭")
                }
            }
        )
    }
}

// 用于预览的 FakeNoteDao
class FakeNoteDao : NoteDao {
    private val notes = listOf(
        Note(id = 1, content = "这是预览的第一条笔记。", timestamp = System.currentTimeMillis()),
        Note(id = 2, content = "这是今天的第二条预览笔记。", timestamp = System.currentTimeMillis())
    )

    override suspend fun insertNote(note: Note) {}

    override fun getTodayNotes(startOfDay: Long): Flow<List<Note>> {
        return flowOf(notes)
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    JournalTheme {
        val fakeNoteDao = remember { FakeNoteDao() }
        val navController = rememberNavController()
        val context = LocalContext.current

        MainScreen(
            navController = navController,
            noteDao = fakeNoteDao,
            context = context,
            onStartSpeechRecognition = {}
        )
    }
}
