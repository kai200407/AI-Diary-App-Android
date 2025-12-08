package com.example.journal.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.util.DateUtils

/**
 * 日记卡片组件
 */
@Composable
fun DiaryCard(
    diary: Diary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = DateUtils.formatDate(diary.date),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "生成于 ${DateUtils.formatTime(diary.createdAt)}",
                style = MaterialTheme.typography.labelSmall
            )

            // 情绪标签
            if (diary.moodLabel != null && diary.moodScore != null) {
                Text(
                    text = "情绪：${diary.moodLabel}（${diary.moodScore}）",
                    style = MaterialTheme.typography.labelSmall,
                    color = getMoodColor(diary.moodScore),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Text(
                text = diary.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun getMoodColor(moodScore: Int): androidx.compose.ui.graphics.Color {
    return when {
        moodScore >= 2 -> MaterialTheme.colorScheme.primary
        moodScore == 1 -> MaterialTheme.colorScheme.tertiary
        moodScore == 0 -> MaterialTheme.colorScheme.outline
        moodScore == -1 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.error
    }
}
