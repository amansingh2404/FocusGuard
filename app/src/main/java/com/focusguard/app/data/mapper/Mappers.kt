package com.focusguard.app.data.mapper

import com.focusguard.app.data.local.entity.*
import com.focusguard.app.domain.entity.*
import java.time.Instant

fun TaskEntity.toDomain() = Task(id, title, description,
    Instant.ofEpochMilli(deadlineEpoch), Priority.valueOf(priority),
    TaskStatus.valueOf(status), createdAt = Instant.ofEpochMilli(createdAtEpoch),
    aiBreakdownRequested = aiBreakdownRequested)
fun Task.toEntity() = TaskEntity(id, title, description,
    deadline.toEpochMilli(), priority.name, status.name, createdAt.toEpochMilli(), aiBreakdownRequested)
fun SubtaskEntity.toDomain() = Subtask(id, parentTaskId, title, estimatedMinutes,
    scheduledStartEpoch?.let { Instant.ofEpochMilli(it) }, isCompleted, orderIndex)
fun Subtask.toEntity() = SubtaskEntity(id, parentTaskId, title, estimatedMinutes,
    scheduledStart?.toEpochMilli(), isCompleted, order)
fun BlockRuleEntity.toDomain() = AppBlockRule(id, packageName, appName, isEnabled, BlockMode.valueOf(blockMode))
fun AppBlockRule.toEntity() = BlockRuleEntity(packageName, id, appName, isEnabled, blockMode.name)
