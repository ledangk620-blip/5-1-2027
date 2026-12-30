package com.example.smartassistant.data.remote

import com.example.smartassistant.BuildConfig
import com.example.smartassistant.data.model.GeminiRequest
import com.example.smartassistant.data.model.GeminiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String = BuildConfig.GEMINI_MODEL,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>
}
