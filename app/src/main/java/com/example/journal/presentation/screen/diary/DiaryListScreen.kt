package com.example.journal.presentation.screen.diary

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.journal.data.local.database.AppDatabase
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.data.repository.NoteRepository
import com.example.journal.presentation.component.DiaryCard
import com.example.journal.util.Constants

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "AI 日记") },
                actions = {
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
        if (allDiaries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text(
                    text = "还没有生成任何日记。\n先去今天记录页面记录一些想法吧～",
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
