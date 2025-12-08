package com.example.journal.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.util.DateUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 情绪图表组件
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun MoodChart(
    diaries: List<Diary>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val dateFormatter = SimpleDateFormat("MM-dd", Locale.getDefault())

    val maxScore = 2f
    val minScore = -2f
    val range = (maxScore - minScore).coerceAtLeast(1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val width = size.width
        val height = size.height
        val stepX = if (diaries.size > 1) width / (diaries.size - 1) else 0f

        // 绘制零线
        val zeroY = height * (1 - (0f - minScore) / range)
        drawLine(
            color = Color.LightGray,
            start = Offset(0f, zeroY),
            end = Offset(width, zeroY),
            strokeWidth = 2f
        )

        // 绘制数据点和连线
        diaries.forEachIndexed { index, diary ->
            val score = diary.moodScore?.toFloat() ?: 0f
            val x = if (diaries.size == 1) width / 2f else stepX * index
            val y = height * (1 - (score - minScore) / range)

            // 绘制连线
            if (index > 0) {
                val prev = diaries[index - 1]
                val prevScore = prev.moodScore?.toFloat() ?: 0f
                val px = if (diaries.size == 1) width / 2f else stepX * (index - 1)
                val py = height * (1 - (prevScore - minScore) / range)

                drawLine(
                    color = Color.Blue,
                    start = Offset(px, py),
                    end = Offset(x, y),
                    strokeWidth = 4f
                )
            }

            // 绘制数据点
            drawCircle(
                color = Color.Blue,
                radius = 8f,
                center = Offset(x, y)
            )

            // 绘制日期标签
            val dateLabel = dateFormatter.format(Date(diary.date))
            drawText(
                textMeasurer = textMeasurer,
                text = dateLabel,
                topLeft = Offset(x - 20.dp.toPx(), y + 10.dp.toPx())
            )

            // 绘制情绪标签
            val moodLabel = diary.moodLabel ?: "-"
            drawText(
                textMeasurer = textMeasurer,
                text = moodLabel,
                topLeft = Offset(x - 10.dp.toPx(), y - 20.dp.toPx())
            )
        }
    }
}
