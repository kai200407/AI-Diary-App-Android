package com.example.journal.presentation.screen.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.data.local.database.entity.Note
import com.example.journal.data.local.preferences.SettingsManager
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.data.repository.NoteRepository
import com.example.journal.domain.usecase.GenerateDiaryUseCase
import com.example.journal.util.DateUtils
import com.example.journal.util.SensitiveWordChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 输入模式枚举
 */
enum class InputMode {
    VOICE,  // 语音输入模式
    TEXT    // 文本输入模式
}

/**
 * MainScreen 的 ViewModel
 */
class MainViewModel(
    private val noteRepository: NoteRepository,
    private val diaryRepository: DiaryRepository,
    private val generateDiaryUseCase: GenerateDiaryUseCase,
    private val context: Context
) : ViewModel() {

    // UI 状态
    sealed class UiState {
        object Idle : UiState()
        object Loading : UiState()
        data class Success(val message: String) : UiState()
        data class Error(val message: String) : UiState()
    }

    // 敏感词警告状态
    data class PrivacyWarning(
        val content: String,
        val warnings: List<String>
    )

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _todayNotes = MutableStateFlow<List<Note>>(emptyList())
    val todayNotes: StateFlow<List<Note>> = _todayNotes.asStateFlow()

    private val _generatedDiaryContent = MutableStateFlow<String?>(null)
    val generatedDiaryContent: StateFlow<String?> = _generatedDiaryContent.asStateFlow()

    // 输入模式状态
    private val _inputMode = MutableStateFlow(
        if (SettingsManager.getDefaultInputMode(context) == "TEXT") InputMode.TEXT else InputMode.VOICE
    )
    val inputMode: StateFlow<InputMode> = _inputMode.asStateFlow()

    // 文本输入内容
    private val _textInputContent = MutableStateFlow("")
    val textInputContent: StateFlow<String> = _textInputContent.asStateFlow()

    // 敏感词警告
    private val _privacyWarning = MutableStateFlow<PrivacyWarning?>(null)
    val privacyWarning: StateFlow<PrivacyWarning?> = _privacyWarning.asStateFlow()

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
     * 切换输入模式
     */
    fun toggleInputMode() {
        _inputMode.value = when (_inputMode.value) {
            InputMode.VOICE -> InputMode.TEXT
            InputMode.TEXT -> InputMode.VOICE
        }
    }

    /**
     * 设置输入模式
     */
    fun setInputMode(mode: InputMode) {
        _inputMode.value = mode
    }

    /**
     * 更新文本输入内容
     */
    fun updateTextInput(content: String) {
        _textInputContent.value = content
    }

    /**
     * 提交文本输入
     */
    fun submitTextInput() {
        val content = _textInputContent.value.trim()
        if (content.isNotEmpty()) {
            addNoteWithPrivacyCheck(content)
            _textInputContent.value = ""
        }
    }

    /**
     * 添加新的笔记（带隐私检测）
     */
    fun addNoteWithPrivacyCheck(content: String) {
        // 检查是否启用隐私检测
        if (SettingsManager.isPrivacyCheckEnabled(context)) {
            val warnings = SensitiveWordChecker.check(content)
            if (warnings.isNotEmpty()) {
                _privacyWarning.value = PrivacyWarning(content, warnings)
                return
            }
        }
        // 无敏感词，直接保存
        addNote(content)
    }

    /**
     * 确认保存（忽略敏感词警告）
     */
    fun confirmSaveWithWarning() {
        _privacyWarning.value?.let { warning ->
            addNote(warning.content)
        }
        _privacyWarning.value = null
    }

    /**
     * 取消保存（敏感词警告）
     */
    fun dismissPrivacyWarning() {
        _privacyWarning.value = null
    }

    /**
     * 添加新的笔记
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
        private val generateDiaryUseCase: GenerateDiaryUseCase,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(noteRepository, diaryRepository, generateDiaryUseCase, context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
