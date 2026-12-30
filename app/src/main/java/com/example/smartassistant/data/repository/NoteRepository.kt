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
                val errorCode = response.code()
                val errorMsg = when (errorCode) {
                    400 -> "Lỗi 400: Yêu cầu không hợp lệ (Bad Request)"
                    403 -> "Lỗi 403: API Key không hợp lệ hoặc bị từ chối truy cập"
                    429 -> "Lỗi 429: Quá giới hạn tần suất gọi API (Rate Limit Exceeded)"
                    else -> "Lỗi HTTP $errorCode: ${response.errorBody()?.string()}"
                }
                Result.failure(Exception(errorMsg))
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
                val errorCode = response.code()
                val errorMsg = when (errorCode) {
                    400 -> "Lỗi 400: Hình ảnh/dữ liệu không định dạng đúng"
                    403 -> "Lỗi 403: API Key Vision từ chối truy cập"
                    429 -> "Lỗi 429: Quá giới hạn lượt xử lý hình ảnh"
                    else -> "Lỗi Vision API ($errorCode): ${response.errorBody()?.string()}"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
