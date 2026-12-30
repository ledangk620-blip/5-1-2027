package com.example.smartassistant.data.repository

import android.graphics.Bitmap
import com.example.smartassistant.BuildConfig
import com.example.smartassistant.data.local.dao.NoteDao
import com.example.smartassistant.data.local.entity.NoteEntity
import com.example.smartassistant.data.remote.GeminiApiService
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class NoteRepository(
    private val noteDao: NoteDao,
    private val apiService: GeminiApiService
) {

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = BuildConfig.GEMINI_MODEL.ifBlank { "gemini-1.5-flash" },
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes(query)

    suspend fun getNoteById(id: Long): NoteEntity? = withContext(Dispatchers.IO) {
        noteDao.getNoteById(id)
    }

    suspend fun insertNote(title: String, content: String, aiSummary: String? = null, isAiGenerated: Boolean = false): Long = withContext(Dispatchers.IO) {
        val note = NoteEntity(
            title = title,
            content = content,
            aiSummary = aiSummary,
            isAiGenerated = isAiGenerated
        )
        noteDao.insertNote(note)
    }

    suspend fun updateNote(note: NoteEntity) = withContext(Dispatchers.IO) {
        val updatedNote = note.copy(updatedAt = System.currentTimeMillis())
        noteDao.updateNote(updatedNote)
    }

    suspend fun deleteNote(note: NoteEntity) = withContext(Dispatchers.IO) {
        noteDao.deleteNote(note)
    }

    suspend fun generateAiContent(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = "Bạn là trợ lý AI chuyên nghiệp về thực đơn nhà hàng. $prompt"
            val response = generativeModel.generateContent(systemPrompt)
            val resultText = response.text
            if (!resultText.isNullOrBlank()) {
                Result.success(resultText)
            } else {
                Result.failure(Exception("Gemini trả về phản hồi rỗng"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi Gemini AI: ${e.localizedMessage}"))
        }
    }

    suspend fun generateMultimodalBitmap(prompt: String, bitmap: Bitmap): Result<String> = withContext(Dispatchers.IO) {
        try {
            val inputContent = content {
                image(bitmap)
                text(prompt)
            }
            val response = generativeModel.generateContent(inputContent)
            val resultText = response.text
            if (!resultText.isNullOrBlank()) {
                Result.success(resultText)
            } else {
                Result.failure(Exception("Gemini Vision trả về phản hồi rỗng"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi Vision API: ${e.localizedMessage}"))
        }
    }
}
