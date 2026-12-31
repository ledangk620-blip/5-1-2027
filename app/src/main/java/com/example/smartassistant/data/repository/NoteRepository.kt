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
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey.contains("YourGeminiApiKeyHere")) {
            return@withContext Result.failure(Exception("Vui lòng điền GEMINI_API_KEY thật trong file local.properties"))
        }

        val systemPrompt = "Bạn là trợ lý AI y tế chuyên nghiệp tư vấn lịch uống thuốc. $prompt"
        val modelsToTry = listOf("gemini-1.5-flash", "gemini-1.5-pro", "gemini-2.0-flash-exp")

        var lastException: Exception? = null
        for (modelName in modelsToTry) {
            try {
                val model = GenerativeModel(modelName = modelName, apiKey = apiKey)
                val response = model.generateContent(systemPrompt)
                val resultText = response.text
                if (!resultText.isNullOrBlank()) {
                    return@withContext Result.success(resultText)
                }
            } catch (e: Exception) {
                lastException = e
            }
        }
        Result.failure(Exception("Lỗi Gemini AI: ${lastException?.localizedMessage ?: "Không thể kết nối với AI"}"))
    }

    suspend fun generateMultimodalBitmap(prompt: String, bitmap: Bitmap): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey.contains("YourGeminiApiKeyHere")) {
            return@withContext Result.failure(Exception("Vui lòng điền GEMINI_API_KEY thật trong file local.properties"))
        }

        val scaledBitmap = scaleBitmap(bitmap, 800)
        val modelsToTry = listOf("gemini-1.5-flash", "gemini-1.5-pro", "gemini-2.0-flash-exp")

        var lastException: Exception? = null
        for (modelName in modelsToTry) {
            try {
                val model = GenerativeModel(modelName = modelName, apiKey = apiKey)
                val inputContent = content {
                    image(scaledBitmap)
                    text(prompt)
                }
                val response = model.generateContent(inputContent)
                val resultText = response.text
                if (!resultText.isNullOrBlank()) {
                    return@withContext Result.success(resultText)
                }
            } catch (e: Exception) {
                lastException = e
            }
        }
        Result.failure(Exception("Lỗi Vision API: ${lastException?.localizedMessage ?: "Không thể xử lý hình ảnh"}"))
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }
        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int
        if (width > height) {
            newWidth = maxDimension
            newHeight = (maxDimension / ratio).toInt()
        } else {
            newHeight = maxDimension
            newWidth = (maxDimension * ratio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
