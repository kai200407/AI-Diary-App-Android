package com.example.journal.presentation.screen.main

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.journal.data.local.database.AppDatabase
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.data.repository.NoteRepository
import com.example.journal.domain.usecase.GenerateDiaryUseCase
import com.example.journal.presentation.component.NoteCard
import com.example.journal.util.Constants

/**
 * 今天记录 / 生成页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    context: Context = LocalContext.current,
    onStartSpeechRecognition: () -> Unit = {}
) {
    // 创建依赖
    val database = AppDatabase.getDatabase(context)
    val noteRepository = NoteRepository(database.noteDao())
    val diaryRepository = DiaryRepository(database.diaryDao())
    val generateDiaryUseCase = GenerateDiaryUseCase(context)

    val viewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(noteRepository, diaryRepository, generateDiaryUseCase)
    )

    val uiState by viewModel.uiState.collectAsState()
    val todayNotes by viewModel.todayNotes.collectAsState()
    val generatedContent by viewModel.generatedDiaryContent.collectAsState()

    // 处理 UI 状态变化
    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is MainViewModel.UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetUiState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "今天 · 记录") },
                actions = {
                    IconButton(onClick = { navController.navigate(Constants.Routes.DIARY_LIST) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = "查看日记列表"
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
                        NoteCard(note = note)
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
                    onClick = { viewModel.generateDiary() },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    enabled = uiState !is MainViewModel.UiState.Loading
                ) {
                    if (uiState is MainViewModel.UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                    } else {
                        Text(text = "生成今日日记")
                    }
                }
            }
        }
    }

    // 弹窗展示生成的日记
    if (generatedContent != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearGeneratedContent() },
            title = { Text(text = "日记已生成并保存") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = generatedContent ?: "",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearGeneratedContent() }) {
                    Text("太棒了")
                }
            }
        )
    }
}
