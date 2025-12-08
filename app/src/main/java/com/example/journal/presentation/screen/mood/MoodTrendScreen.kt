package com.example.journal.presentation.screen.mood

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.journal.data.local.database.AppDatabase
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.presentation.component.MoodChart

/**
 * 情绪趋势页
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodTrendScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val diaryRepository = DiaryRepository(database.diaryDao())

    val viewModel: MoodViewModel = viewModel(
        factory = MoodViewModel.Factory(diaryRepository)
    )

    val sortedDiaries by viewModel.sortedMoodDiaries.collectAsState()
    val trendDescription = viewModel.getMoodTrendDescription()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "情绪趋势") },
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
                // 情绪趋势描述
                Text(
                    text = trendDescription,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 情绪图表
                MoodChart(diaries = sortedDiaries)

                Spacer(modifier = Modifier.height(16.dp))

                // 统计信息
                Text(
                    text = "最近 ${sortedDiaries.size} 天的情绪记录",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
