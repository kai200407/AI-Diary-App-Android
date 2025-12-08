package com.example.journal.presentation.screen.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.data.local.database.entity.Note
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.data.repository.NoteRepository
import com.example.journal.domain.usecase.GenerateDiaryUseCase
import com.example.journal.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MainScreen 的 ViewModel
 */
class MainViewModel(
    private val noteRepository: NoteRepository,
    private val diaryRepository: DiaryRepository,
    private val generateDiaryUseCase: GenerateDiaryUseCase
) : ViewModel() {

    // UI 状态
    sealed class UiState {
        object Idle : UiState()
        object Loading : UiState()
        data class Success(val message: String) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _todayNotes = MutableStateFlow<List<Note>>(emptyList())
    val todayNotes: StateFlow<List<Note>> = _todayNotes.asStateFlow()

    private val _generatedDiaryContent = MutableStateFlow<String?>(null)
    val generatedDiaryContent: StateFlow<String?> = _generatedDiaryContent.asStateFlow()

    private val startOfDay = DateUtils.getStartOfToday()

    init {
        loadTodayNotes()
    }

    private fun loadTodayNotes() {
        viewModelScope.launch {
            noteRepository.getTodayNotes(startOfDay).collect { notes ->
                _todayNotes.value = notes
            }
        }
    }

    /**
     * 添加新的笔记（语音识别结果）
     */
    fun addNote(content: String) {
        viewModelScope.launch {
            val note = Note(
                content = content,
                timestamp = System.currentTimeMillis()
            )
            noteRepository.insertNote(note)
        }
    }

    /**
     * 删除笔记
     */
    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            noteRepository.deleteNoteById(noteId)
        }
    }

    /**
     * 生成今日日记
     */
    fun generateDiary() {
        val notes = _todayNotes.value
        if (notes.isEmpty()) {
            _uiState.value = UiState.Error("请先记录一些笔记再生成日记")
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading

            try {
                val notesContent = notes.map { it.content }
                val result = generateDiaryUseCase.execute(notesContent)

                // 保存日记
                val newDiary = Diary(
                    date = startOfDay,
                    content = result.content,
                    createdAt = System.currentTimeMillis(),
                    todoRaw = if (result.todoList.isEmpty()) null
                    else result.todoList.joinToString("\n"),
                    moodLabel = result.moodLabel,
                    moodScore = result.moodScore
                )
                val diaryId = diaryRepository.insertDiary(newDiary)

                // 关联笔记到日记
                notes.forEach { note ->
                    noteRepository.updateNote(note.copy(diaryId = diaryId))
                }

                _generatedDiaryContent.value = result.content
                _uiState.value = UiState.Success("日记生成成功！")

            } catch (e: IllegalStateException) {
                _uiState.value = UiState.Error(e.message ?: "生成日记失败")
            } catch (e: Exception) {
                _uiState.value = UiState.Error("生成日记出错：${e.message}")
            }
        }
    }

    /**
     * 清除生成的日记内容（关闭弹窗后）
     */
    fun clearGeneratedContent() {
        _generatedDiaryContent.value = null
    }

    /**
     * 重置 UI 状态
     */
    fun resetUiState() {
        _uiState.value = UiState.Idle
    }

    /**
     * ViewModel Factory
     */
    class Factory(
        private val noteRepository: NoteRepository,
        private val diaryRepository: DiaryRepository,
        private val generateDiaryUseCase: GenerateDiaryUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(noteRepository, diaryRepository, generateDiaryUseCase) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
