package com.example.journal.presentation.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.journal.data.speech.SpeechRecognitionState

/**
 * 语音状态指示器
 * 显示当前语音识别的状态
 */
@Composable
fun VoiceStateIndicator(
    state: SpeechRecognitionState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            is SpeechRecognitionState.Idle -> {
                IdleIndicator()
            }
            is SpeechRecognitionState.Listening -> {
                ListeningIndicator()
            }
            is SpeechRecognitionState.Processing -> {
                ProcessingIndicator()
            }
            is SpeechRecognitionState.Result -> {
                ResultIndicator(isFinal = state.isFinal)
            }
            is SpeechRecognitionState.Error -> {
                ErrorIndicator()
            }
        }
    }
}

/**
 * 空闲状态 - 静止圆环
 */
@Composable
private fun IdleIndicator() {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

/**
 * 监听状态 - 脉冲动画
 */
@Composable
private fun ListeningIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "listening")
    
    // 外圈脉冲
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse1"
    )
    
    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha1"
    )
    
    // 第二圈脉冲（延迟）
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing, delayMillis = 300),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse2"
    )
    
    val alpha2 by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing, delayMillis = 300),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha2"
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center) {
        // 第二圈
        Box(
            modifier = Modifier
                .size(60.dp)
                .scale(scale2)
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = alpha2))
        )
        
        // 第一圈
        Box(
            modifier = Modifier
                .size(60.dp)
                .scale(scale1)
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = alpha1))
        )
        
        // 中心圆
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(primaryColor)
        )
    }
}

/**
 * 处理状态 - 旋转加载
 */
@Composable
private fun ProcessingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "processing")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(60.dp)) {
            drawArc(
                color = primaryColor.copy(alpha = 0.3f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx())
            )
            drawArc(
                color = primaryColor,
                startAngle = rotation,
                sweepAngle = 90f,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx())
            )
        }
        
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = 0.2f))
        )
    }
}

/**
 * 结果状态 - 成功指示
 */
@Composable
private fun ResultIndicator(isFinal: Boolean) {
    val color = if (isFinal) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isFinal) "✓" else "...",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

/**
 * 错误状态
 */
@Composable
private fun ErrorIndicator() {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.error),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "!",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onError
        )
    }
}

/**
 * 带状态文字的语音指示器
 */
@Composable
fun VoiceStateIndicatorWithLabel(
    state: SpeechRecognitionState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        VoiceStateIndicator(state = state)
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = when (state) {
                is SpeechRecognitionState.Idle -> "点击开始录音"
                is SpeechRecognitionState.Listening -> "正在聆听..."
                is SpeechRecognitionState.Processing -> "正在识别..."
                is SpeechRecognitionState.Result -> if (state.isFinal) "识别完成" else "识别中..."
                is SpeechRecognitionState.Error -> "识别失败"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = when (state) {
                is SpeechRecognitionState.Error -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

/**
 * 波形动画指示器
 */
@Composable
fun WaveformIndicator(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 5
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    
    Row(
        modifier = modifier.height(40.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(barCount) { index ->
            val delay = index * 100
            
            val height by infiniteTransition.animateFloat(
                initialValue = 8f,
                targetValue = if (isActive) 40f else 8f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600,
                        delayMillis = delay,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar$index"
            )
            
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(height.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}
