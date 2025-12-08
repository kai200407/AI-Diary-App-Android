package com.example.journal.presentation.screen.diary

import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.journal.data.local.database.AppDatabase
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.data.repository.NoteRepository
import com.example.journal.presentation.component.NoteCard
import com.example.journal.util.DateUtils
import com.example.journal.util.ExportManager
import kotlinx.coroutines.launch

/**
 * 日记详情页 - 增强版，支持导出
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryDetailScreen(
    navController: NavController,
    diaryId: Long
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val diaryRepository = DiaryRepository(database.diaryDao())
    val noteRepository = NoteRepository(database.noteDao())

    val viewModel: DiaryViewModel = viewModel(
        factory = DiaryViewModel.Factory(diaryRepository, noteRepository)
    )

    val diary by viewModel.selectedDiary.collectAsState()
    val relatedNotes by viewModel.relatedNotes.collectAsState()

    LaunchedEffect(diaryId) {
        viewModel.loadDiaryDetail(diaryId)
    }

    val todoList = viewModel.getTodoList(diary)

    // 导出 BottomSheet 状态
    var showExportSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = if (diary != null) {
                        "${DateUtils.formatDate(diary!!.date)} 的日记"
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
        },
        floatingActionButton = {
            if (diary != null) {
                FloatingActionButton(
                    onClick = { showExportSheet = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "导出"
                    )
                }
            }
        }
    ) { innerPadding ->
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
                        text = DateUtils.formatDate(diary!!.date),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "生成于 ${DateUtils.formatTime(diary!!.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    // 情绪标签
                    if (diary!!.moodLabel != null && diary!!.moodScore != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            val color = when {
                                diary!!.moodScore!! >= 2 -> MaterialTheme.colorScheme.primary
                                diary!!.moodScore == 1 -> MaterialTheme.colorScheme.tertiary
                                diary!!.moodScore == 0 -> MaterialTheme.colorScheme.outline
                                diary!!.moodScore == -1 -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.error
                            }
                            Card {
                                Text(
                                    text = "情绪：${diary!!.moodLabel}（${diary!!.moodScore}）",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = color,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = diary!!.content,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // 待办清单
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

                // 关联的笔记
                if (relatedNotes.isNotEmpty()) {
                    item {
                        Text(
                            text = "关联的碎片想法",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(relatedNotes) { note ->
                        NoteCard(note = note, showTime = true)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp)) // FAB 空间
                }
            }
        }
    }

    // 导出 BottomSheet
    if (showExportSheet && diary != null) {
        ModalBottomSheet(
            onDismissRequest = { showExportSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "导出日记",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Markdown 导出
                TextButton(
                    onClick = {
                        scope.launch {
                            val content = ExportManager.exportToMarkdown(diary!!)
                            val fileName = ExportManager.generateFileName(diary!!, ExportManager.ExportFormat.MARKDOWN)
                            val uri = ExportManager.saveToDownloads(context, content, fileName)
                            if (uri != null) {
                                Toast.makeText(context, "已导出到 Downloads/$fileName", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "导出失败", Toast.LENGTH_SHORT).show()
                            }
                            showExportSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📝", modifier = Modifier.padding(end = 12.dp))
                        Column {
                            Text("Markdown 格式")
                            Text(
                                "适合 Notion、Obsidian 等笔记软件",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 纯文本导出
                TextButton(
                    onClick = {
                        scope.launch {
                            val content = ExportManager.exportToText(diary!!)
                            val fileName = ExportManager.generateFileName(diary!!, ExportManager.ExportFormat.TEXT)
                            val uri = ExportManager.saveToDownloads(context, content, fileName)
                            if (uri != null) {
                                Toast.makeText(context, "已导出到 Downloads/$fileName", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "导出失败", Toast.LENGTH_SHORT).show()
                            }
                            showExportSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📄", modifier = Modifier.padding(end = 12.dp))
                        Column {
                            Text("纯文本格式")
                            Text(
                                "通用格式，可直接阅读",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

