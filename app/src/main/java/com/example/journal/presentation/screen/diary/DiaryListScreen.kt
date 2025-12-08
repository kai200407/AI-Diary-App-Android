package com.example.journal.presentation.screen.diary

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.journal.data.local.database.AppDatabase
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.data.repository.NoteRepository
import com.example.journal.presentation.component.DiaryCard
import com.example.journal.util.Constants
import com.example.journal.util.ExportManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 日记列表页
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryListScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val diaryRepository = DiaryRepository(database.diaryDao())
    val noteRepository = NoteRepository(database.noteDao())

    val viewModel: DiaryViewModel = viewModel(
        factory = DiaryViewModel.Factory(diaryRepository, noteRepository)
    )

    val allDiaries by viewModel.allDiaries.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "AI 日记") },
                actions = {
                    // 批量导出按钮
                    IconButton(onClick = {
                        if (allDiaries.isNotEmpty()) {
                            val content = ExportManager.exportMultiple(allDiaries, ExportManager.ExportFormat.MARKDOWN)
                            val fileName = ExportManager.generateBatchFileName(ExportManager.ExportFormat.MARKDOWN)
                            CoroutineScope(Dispatchers.IO).launch {
                                ExportManager.saveToDownloads(context, content, fileName)
                            }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "批量导出"
                        )
                    }
                    IconButton(onClick = { navController.navigate(Constants.Routes.MOOD_TREND) }) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "情绪趋势"
                        )
                    }
                    IconButton(onClick = { navController.navigate(Constants.Routes.TODAY) }) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = "今天记录"
                        )
                    }
                    IconButton(onClick = { navController.navigate(Constants.Routes.SETTINGS) }) {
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
                .padding(innerPadding)
        ) {
            // 搜索栏
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchDiaries(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("搜索日记内容...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "搜索")
                },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { viewModel.clearSearch() }) {
                            Icon(Icons.Default.Close, contentDescription = "清除")
                        }
                    }
                } else null,
                singleLine = true
            )

            if (allDiaries.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (searchQuery.isNotEmpty()) "没有找到匹配的日记" else "还没有生成任何日记。\n先去今天记录页面记录一些想法吧～",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(allDiaries) { diary ->
                        DiaryCard(
                            diary = diary,
                            onClick = {
                                navController.navigate(Constants.Routes.diaryDetail(diary.id))
                            }
                        )
                    }
                }
            }
        }
    }
}
