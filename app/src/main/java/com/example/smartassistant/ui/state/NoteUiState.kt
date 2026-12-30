package com.example.smartassistant.ui.state

sealed interface NoteUiState {
    object Idle : NoteUiState
    object Loading : NoteUiState
    data class Success(val message: String) : NoteUiState
    data class Error(val errorMessage: String) : NoteUiState
}
