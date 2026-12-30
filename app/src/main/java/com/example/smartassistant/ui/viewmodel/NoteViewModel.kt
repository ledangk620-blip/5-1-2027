package com.example.smartassistant.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartassistant.data.local.AppDatabase
import com.example.smartassistant.data.local.entity.NoteEntity
import com.example.smartassistant.data.remote.RetrofitClient
import com.example.smartassistant.data.repository.NoteRepository
import com.example.smartassistant.ui.state.NoteUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val allNotes: StateFlow<List<NoteEntity>>

    private val _uiState = MutableStateFlow<NoteUiState>(NoteUiState.Idle)
    val uiState: StateFlow<NoteUiState> = _uiState.asStateFlow()

    init {
        val noteDao = AppDatabase.getInstance(application).noteDao()
        val apiService = RetrofitClient.geminiApiService
        repository = NoteRepository(noteDao, apiService)

        allNotes = _searchQuery.flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allNotes
            } else {
                repository.searchNotes(query)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun generateWithAi(prompt: String) {
        if (prompt.isBlank()) {
            _uiState.value = NoteUiState.Error("Vui lòng nhập câu hỏi hoặc yêu cầu cho Gemini AI")
            return
        }

        viewModelScope.launch {
            _uiState.value = NoteUiState.Loading
            val result = repository.generateAiContent(prompt)
            result.onSuccess { aiResultText ->
                _uiState.value = NoteUiState.Success(aiResultText)
            }.onFailure { exception ->
                _uiState.value = NoteUiState.Error(exception.message ?: "Lỗi kết nối tới Gemini AI")
            }
        }
    }

    fun generateFromImage(prompt: String, base64Image: String, mimeType: String = "image/jpeg") {
        viewModelScope.launch {
            _uiState.value = NoteUiState.Loading
            val result = repository.generateMultimodalContent(prompt, base64Image, mimeType)
            result.onSuccess { aiResultText ->
                _uiState.value = NoteUiState.Success(aiResultText)
            }.onFailure { exception ->
                _uiState.value = NoteUiState.Error(exception.message ?: "Lỗi xử lý hình ảnh với Gemini Vision")
            }
        }
    }

    fun addManualNote(title: String, content: String, aiSummary: String? = null) {
        if (title.isBlank() || content.isBlank()) {
            _uiState.value = NoteUiState.Error("Tiêu đề và nội dung không được để rỗng")
            return
        }
        viewModelScope.launch {
            repository.insertNote(title = title, content = content, aiSummary = aiSummary)
            _uiState.value = NoteUiState.Success("Đã lưu ghi chú vào Room DB!")
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note)
            _uiState.value = NoteUiState.Success("Đã cập nhật ghi chú!")
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun resetUiState() {
        _uiState.value = NoteUiState.Idle
    }
}
