package com.example.journal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
 * 日记详情页
 *
 * 展示：
 * - 日记内容
 * - 生成日期 & 时间
 * - （可选）情绪标签 + 评分
 * - （可选）从日记中抽取的待办清单（todoRaw）
 * - （可选）关联的碎片 Note 列表
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryDetailScreen(
    navController: NavController,
    diaryId: Long,
    diaryDao: DiaryDao,
    noteDao: NoteDao
) {
    val diaryState by diaryDao.getDiaryById(diaryId).collectAsState(initial = null)
    val notesState by noteDao.getNotesByDiaryId(diaryId).collectAsState(initial = emptyList())

    val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val diary = diaryState
                    val title = if (diary != null) {
                        "${dateFormatter.format(Date(diary.date))} 的日记"
                    } else {
                        "日记详情"
                    }
                    Text(text = title)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val diary = diaryState

        if (diary == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text(
                    text = "未找到该日记，可能已被删除。",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                item {
                    Text(
                        text = dateFormatter.format(Date(diary.date)),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "生成于 ${timeFormatter.format(Date(diary.createdAt))}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    // 情绪标签
                    if (diary.moodLabel != null && diary.moodScore != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val color = when {
                                diary.moodScore >= 2 -> MaterialTheme.colorScheme.primary
                                diary.moodScore == 1 -> MaterialTheme.colorScheme.tertiary
                                diary.moodScore == 0 -> MaterialTheme.colorScheme.outline
                                diary.moodScore == -1 -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.error
                            }
                            Card {
                                Text(
                                    text = "情绪：${diary.moodLabel}（${diary.moodScore}）",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = color,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = diary.content,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // 待办清单展示（来自 Diary.todoRaw）
                val todoList = diary.todoRaw
                    ?.lineSequence()
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    ?.take(10)
                    ?.toList()
                    ?: emptyList()

                if (todoList.isNotEmpty()) {
                    item {
                        Text(
                            text = "待办清单",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(todoList) { todo ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "· $todo",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                if (notesState.isNotEmpty()) {
                    item {
                        Text(
                            text = "关联的碎片想法",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(notesState) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Preview 用的 Fake Dao
class FakeDetailDiaryDao : DiaryDao {
    private val diary = Diary(
        id = 1,
        date = System.currentTimeMillis(),
        content = "这是一篇预览用的日记全文内容，用于展示详情页效果。",
        createdAt = System.currentTimeMillis(),
        moodLabel = "平静",
        moodScore = 1,
        todoRaw = "- [ ] 完成 AI 编程\n- [x] 学习 Jetpack Compose"
    )

    override suspend fun insertDiary(diary: Diary): Long = 1L
    override fun getDiaryByDate(date: Long): Flow<Diary?> = flowOf(diary)
    override suspend fun deleteDiaryByDate(date: Long) {}
    override fun getAllDiaries(): Flow<List<Diary>> = flowOf(listOf(diary))
    override fun getDiaryById(id: Long): Flow<Diary?> = flowOf(diary)
    override fun getRecentDiaries(limit: Int): Flow<List<Diary>> = flowOf(listOf(diary).take(limit))
}

class FakeDetailNoteDao : NoteDao {
    private val notes = listOf(
        Note(id = 1, content = "预览用碎片 1", timestamp = System.currentTimeMillis(), diaryId = 1),
        Note(id = 2, content = "预览用碎片 2", timestamp = System.currentTimeMillis(), diaryId = 1)
    )

    override suspend fun insertNote(note: Note) {}
    override suspend fun updateNote(note: Note) {}
    override fun getTodayNotes(startOfDay: Long): Flow<List<Note>> = flowOf(emptyList())
    override fun getNotesByDiaryId(diaryId: Long): Flow<List<Note>> = flowOf(notes)
}

@Preview(showBackground = true)
@Composable
fun DiaryDetailScreenPreview() {
    JournalTheme {
        val navController = rememberNavController()
        val fakeDiaryDao = FakeDetailDiaryDao()
        val fakeNoteDao = FakeDetailNoteDao()

        DiaryDetailScreen(
            navController = navController,
            diaryId = 1L,
            diaryDao = fakeDiaryDao,
            noteDao = fakeNoteDao
        )
    }
}
