package com.example.journal.presentation.screen.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.data.local.database.entity.Note
import com.example.journal.data.repository.DiaryRepository
import com.example.journal.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * DiaryListScreen 和 DiaryDetailScreen 的 ViewModel
 */
class DiaryViewModel(
    private val diaryRepository: DiaryRepository,
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _allDiaries = MutableStateFlow<List<Diary>>(emptyList())
    val allDiaries: StateFlow<List<Diary>> = _allDiaries.asStateFlow()

    private val _selectedDiary = MutableStateFlow<Diary?>(null)
    val selectedDiary: StateFlow<Diary?> = _selectedDiary.asStateFlow()

    private val _relatedNotes = MutableStateFlow<List<Note>>(emptyList())
    val relatedNotes: StateFlow<List<Note>> = _relatedNotes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // 搜索关键词
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadAllDiaries()
    }

    private fun loadAllDiaries() {
        viewModelScope.launch {
            diaryRepository.getAllDiaries().collect { diaries ->
                _allDiaries.value = diaries
            }
        }
    }

    /**
     * 执行搜索
     */
    fun searchDiaries(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            loadAllDiaries()
        } else {
            viewModelScope.launch {
                diaryRepository.searchByContent(query).collect { diaries ->
                    _allDiaries.value = diaries
                }
            }
        }
    }

    /**
     * 清除搜索
     */
    fun clearSearch() {
        _searchQuery.value = ""
        loadAllDiaries()
    }

    /**
     * 加载指定日记的详情
     */
    fun loadDiaryDetail(diaryId: Long) {
        viewModelScope.launch {
            _isLoading.value = true

            // 加载日记
            diaryRepository.getDiaryById(diaryId).collect { diary ->
                _selectedDiary.value = diary
                _isLoading.value = false
            }
        }

        // 加载关联的笔记
        viewModelScope.launch {
            noteRepository.getNotesByDiaryId(diaryId).collect { notes ->
                _relatedNotes.value = notes
            }
        }
    }

    /**
     * 删除日记
     */
    fun deleteDiary(diaryId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            diaryRepository.deleteDiaryById(diaryId)
            onComplete()
        }
    }

    /**
     * 获取待办清单列表
     */
    fun getTodoList(diary: Diary?): List<String> {
        return diary?.todoRaw
            ?.lineSequence()
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.take(10)
            ?.toList()
            ?: emptyList()
    }

    /**
     * ViewModel Factory
     */
    class Factory(
        private val diaryRepository: DiaryRepository,
        private val noteRepository: NoteRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DiaryViewModel::class.java)) {
                return DiaryViewModel(diaryRepository, noteRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
