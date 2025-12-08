package com.example.journal.presentation.screen.mood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MoodTrendScreen 的 ViewModel
 */
class MoodViewModel(
    private val diaryRepository: DiaryRepository
) : ViewModel() {

    private val _recentDiaries = MutableStateFlow<List<Diary>>(emptyList())
    val recentDiaries: StateFlow<List<Diary>> = _recentDiaries.asStateFlow()

    private val _sortedMoodDiaries = MutableStateFlow<List<Diary>>(emptyList())
    val sortedMoodDiaries: StateFlow<List<Diary>> = _sortedMoodDiaries.asStateFlow()

    private val _averageMoodScore = MutableStateFlow<Float?>(null)
    val averageMoodScore: StateFlow<Float?> = _averageMoodScore.asStateFlow()

    init {
        loadRecentDiaries()
    }

    private fun loadRecentDiaries(limit: Int = Constants.RECENT_DIARY_LIMIT) {
        viewModelScope.launch {
            diaryRepository.getRecentDiaries(limit).collect { diaries ->
                _recentDiaries.value = diaries

                // 过滤并排序有情绪数据的日记
                val diariesWithMood = diaries
                    .filter { it.moodScore != null }
                    .sortedBy { it.date }
                _sortedMoodDiaries.value = diariesWithMood

                // 计算平均情绪分数
                if (diariesWithMood.isNotEmpty()) {
                    val sum = diariesWithMood.mapNotNull { it.moodScore }.sum()
                    _averageMoodScore.value = sum.toFloat() / diariesWithMood.size
                } else {
                    _averageMoodScore.value = null
                }
            }
        }
    }

    /**
     * 刷新数据
     */
    fun refresh(limit: Int = Constants.RECENT_DIARY_LIMIT) {
        loadRecentDiaries(limit)
    }

    /**
     * 获取情绪趋势描述
     */
    fun getMoodTrendDescription(): String {
        val avg = _averageMoodScore.value ?: return "暂无数据"
        return when {
            avg >= 1.5 -> "最近心情很不错！继续保持 😊"
            avg >= 0.5 -> "心情整体偏积极 🙂"
            avg >= -0.5 -> "心情比较平稳 😐"
            avg >= -1.5 -> "最近可能有点小压力，注意调节 😔"
            else -> "最近心情不太好，要好好照顾自己 💪"
        }
    }

    /**
     * ViewModel Factory
     */
    class Factory(
        private val diaryRepository: DiaryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MoodViewModel::class.java)) {
                return MoodViewModel(diaryRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
