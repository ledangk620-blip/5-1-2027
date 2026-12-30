package com.example.smartassistant.data.model

import com.google.gson.annotations.SerializedName

data class GeminiRequest(
    @SerializedName("contents")
    val contents: List<Content>,
    @SerializedName("systemInstruction")
    val systemInstruction: SystemInstruction? = null
)

data class Content(
    @SerializedName("parts")
    val parts: List<Part>,
    @SerializedName("role")
    val role: String = "user"
)

data class Part(
    @SerializedName("text")
    val text: String? = null,
    @SerializedName("inlineData")
    val inlineData: InlineData? = null
)

data class InlineData(
    @SerializedName("mimeType")
    val mimeType: String,
    @SerializedName("data")
    val data: String
)

data class SystemInstruction(
    @SerializedName("parts")
    val parts: List<Part>
)
