package com.example.journal.presentation.screen.note

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.journal.data.local.database.entity.Note
import com.example.journal.data.repository.NoteRepository
import com.example.journal.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * 笔记历史 ViewModel
 */
class NoteHistoryViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    // 所有有笔记的日期列表
    private val _noteDates = MutableStateFlow<List<Long>>(emptyList())
    val noteDates: StateFlow<List<Long>> = _noteDates.asStateFlow()

    // 当前选中日期
    private val _selectedDate = MutableStateFlow<Long?>(null)
    val selectedDate: StateFlow<Long?> = _selectedDate.asStateFlow()

    // 选中日期的笔记列表
    private val _selectedDateNotes = MutableStateFlow<List<Note>>(emptyList())
    val selectedDateNotes: StateFlow<List<Note>> = _selectedDateNotes.asStateFlow()

    // 笔记总数
    private val _totalNoteCount = MutableStateFlow(0)
    val totalNoteCount: StateFlow<Int> = _totalNoteCount.asStateFlow()

    init {
        loadNoteDates()
        loadTotalCount()
    }

    /**
     * 加载所有有笔记的日期
     */
    private fun loadNoteDates() {
        viewModelScope.launch {
            noteRepository.getAllNoteDates().collect { dates ->
                _noteDates.value = dates
                // 默认选中第一个日期（最近的）
                if (dates.isNotEmpty() && _selectedDate.value == null) {
                    selectDate(dates.first())
                }
            }
        }
    }

    /**
     * 加载笔记总数
     */
    private fun loadTotalCount() {
        viewModelScope.launch {
            noteRepository.getNoteCount().collect { count ->
                _totalNoteCount.value = count
            }
        }
    }

    /**
     * 选中某个日期
     */
    fun selectDate(dateTimestamp: Long) {
        _selectedDate.value = dateTimestamp
        loadNotesForDate(dateTimestamp)
    }

    /**
     * 加载指定日期的笔记
     */
    private fun loadNotesForDate(dateTimestamp: Long) {
        viewModelScope.launch {
            val startOfDay = dateTimestamp
            val endOfDay = startOfDay + 24 * 60 * 60 * 1000 // +1 天

            noteRepository.getNotesByDateRange(startOfDay, endOfDay).collect { notes ->
                _selectedDateNotes.value = notes
            }
        }
    }

    /**
     * 删除笔记
     */
    fun deleteNote(note: Note) {
        viewModelScope.launch {
            noteRepository.deleteNote(note)
        }
    }

    /**
     * 格式化日期为可读字符串
     */
    fun formatDateHeader(timestamp: Long): String {
        val today = DateUtils.getStartOfToday()
        val yesterday = today - 24 * 60 * 60 * 1000

        return when {
            timestamp >= today -> "今天"
            timestamp >= yesterday -> "昨天"
            else -> DateUtils.formatDate(timestamp)
        }
    }

    /**
     * ViewModel 工厂
     */
    class Factory(private val noteRepository: NoteRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NoteHistoryViewModel(noteRepository) as T
        }
    }
}
