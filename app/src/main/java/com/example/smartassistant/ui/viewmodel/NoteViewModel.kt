package com.example.smartassistant.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartassistant.data.local.AppDatabase
import com.example.smartassistant.data.local.entity.NoteEntity
import com.example.smartassistant.data.remote.RetrofitClient
import com.example.smartassistant.data.repository.NoteRepository
import com.example.smartassistant.ui.state.NoteUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository

    val allNotes: StateFlow<List<NoteEntity>>

    private val _uiState = MutableStateFlow<NoteUiState>(NoteUiState.Idle)
    val uiState: StateFlow<NoteUiState> = _uiState.asStateFlow()

    init {
        val noteDao = AppDatabase.getInstance(application).noteDao()
        val apiService = RetrofitClient.geminiApiService
        repository = NoteRepository(noteDao, apiService)

        allNotes = repository.allNotes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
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
                repository.insertNote(
                    title = "AI Note: ${prompt.take(25)}...",
                    content = aiResultText,
                    aiSummary = "Gợi ý từ Gemini AI",
                    isAiGenerated = true
                )
            }.onFailure { exception ->
                _uiState.value = NoteUiState.Error(exception.message ?: "Lỗi kết nối tới Gemini AI")
            }
        }
    }

    fun addManualNote(title: String, content: String) {
        if (title.isBlank() || content.isBlank()) {
            _uiState.value = NoteUiState.Error("Tiêu đề và nội dung không được để rỗng")
            return
        }
        viewModelScope.launch {
            repository.insertNote(title = title, content = content)
            _uiState.value = NoteUiState.Success("Đã lưu ghi chú vào Room DB!")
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
