package com.focusguard.app.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.POST

interface AiApiService {
    @POST("v1/chat/completions")
    suspend fun chatCompletion(@Body request: ChatCompletionRequest): ChatCompletionResponse
}
data class ChatCompletionRequest(
    val model: String = "gpt-4o-mini", val messages: List<ChatMessage>,
    @SerializedName("response_format") val responseFormat: ResponseFormat = ResponseFormat("json_object"),
    val temperature: Double = 0.3, @SerializedName("max_tokens") val maxTokens: Int = 1000
)
data class ChatMessage(val role: String, val content: String)
data class ResponseFormat(val type: String)
data class ChatCompletionResponse(val choices: List<Choice>)
data class Choice(val message: ChatMessage)
data class BreakdownDto(val subtasks: List<SubtaskDto>, val suggestedSchedule: String, val totalEstimatedMinutes: Int)
data class SubtaskDto(val title: String, val estimatedMinutes: Int, val order: Int)
