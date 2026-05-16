package com.focusguard.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String, val title: String, val description: String,
    val deadlineEpoch: Long, val priority: String, val status: String,
    val createdAtEpoch: Long, val aiBreakdownRequested: Boolean = false
)
