package com.focusguard.app.data.repository

import com.focusguard.app.data.remote.*
import com.focusguard.app.domain.entity.Subtask
import com.focusguard.app.domain.entity.Task
import com.focusguard.app.domain.repository.*
import com.google.gson.Gson
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class AiRepositoryImpl @Inject constructor(private val api: AiApiService) : AiRepository {
    override suspend fun breakdownTask(task: Task): Result<AiBreakdownResult> = runCatching {
        val resp = api.chatCompletion(ChatCompletionRequest(messages = listOf(ChatMessage("user", buildPrompt(task)))))
        parseResponse(resp.choices.first().message.content, task.id, task.createdAt)
    }
    private fun buildPrompt(task: Task) = "Break down this task into 3-6 subtasks. Return ONLY valid JSON: {"subtasks":[{"title":"string","estimatedMinutes":30,"order":0}],"suggestedSchedule":"string","totalEstimatedMinutes":120}\nTask: ${task.title}\nDescription: ${task.description}\nPriority: ${task.priority.name}"
    private fun parseResponse(json: String, taskId: String, base: Instant): AiBreakdownResult {
        val dto = Gson().fromJson(json, BreakdownDto::class.java)
        var offset = 0L
        val subtasks = dto.subtasks.map { s ->
            val start = base.plusSeconds(offset * 60); offset += s.estimatedMinutes
            Subtask(UUID.randomUUID().toString(), taskId, s.title, s.estimatedMinutes, start, false, s.order)
        }
        return AiBreakdownResult(subtasks, dto.suggestedSchedule, dto.totalEstimatedMinutes)
    }
}
