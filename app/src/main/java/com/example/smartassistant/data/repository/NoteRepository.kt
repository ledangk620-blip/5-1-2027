package com.example.smartassistant.data.repository

import com.example.smartassistant.data.local.dao.NoteDao
import com.example.smartassistant.data.local.entity.NoteEntity
import com.example.smartassistant.data.model.Content
import com.example.smartassistant.data.model.GeminiRequest
import com.example.smartassistant.data.model.InlineData
import com.example.smartassistant.data.model.Part
import com.example.smartassistant.data.model.SystemInstruction
import com.example.smartassistant.data.remote.GeminiApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class NoteRepository(
    private val noteDao: NoteDao,
    private val apiService: GeminiApiService
) {

    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    suspend fun insertNote(title: String, content: String, aiSummary: String? = null, isAiGenerated: Boolean = false): Long {
        val note = NoteEntity(
            title = title,
            content = content,
            aiSummary = aiSummary,
            isAiGenerated = isAiGenerated
        )
        return noteDao.insertNote(note)
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    suspend fun generateAiContent(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val systemInstruction = SystemInstruction(
                parts = listOf(
                    Part(text = "Bạn là trợ lý học tập cá nhân thông minh. Trả lời bằng tiếng Việt ngắn gọn, súc tích và chính xác.")
                )
            )
            val request = GeminiRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = prompt)))
                ),
                systemInstruction = systemInstruction
            )

            val response = apiService.generateContent(request = request)
            if (response.isSuccessful) {
                val resultText = response.body()
                    ?.candidates
                    ?.firstOrNull()
                    ?.content
                    ?.parts
                    ?.firstOrNull()
                    ?.text

                if (!resultText.isNullOrBlank()) {
                    Result.success(resultText)
                } else {
                    Result.failure(Exception("Gemini trả về phản hồi rỗng"))
                }
            } else {
                Result.failure(Exception("Lỗi API (${response.code()}): ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateMultimodalContent(prompt: String, imageBase64: String, mimeType: String = "image/jpeg"): Result<String> = withContext(Dispatchers.IO) {
        try {
            val parts = listOf(
                Part(text = prompt),
                Part(inlineData = InlineData(mimeType = mimeType, data = imageBase64))
            )
            val request = GeminiRequest(
                contents = listOf(Content(parts = parts))
            )

            val response = apiService.generateContent(request = request)
            if (response.isSuccessful) {
                val resultText = response.body()
                    ?.candidates
                    ?.firstOrNull()
                    ?.content
                    ?.parts
                    ?.firstOrNull()
                    ?.text

                if (!resultText.isNullOrBlank()) {
                    Result.success(resultText)
                } else {
                    Result.failure(Exception("Gemini Vision trả về phản hồi rỗng"))
                }
            } else {
                Result.failure(Exception("Lỗi Vision API (${response.code()}): ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
