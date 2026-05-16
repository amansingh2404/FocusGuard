package com.focusguard.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey val id: String, val startEpoch: Long,
    val endEpoch: Long?, val tasksCompleted: Int = 0
)
