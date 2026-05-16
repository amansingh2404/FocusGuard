package com.focusguard.app.data.local.entity

import androidx.room.*

@Entity(
    tableName = "subtasks",
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"],
        childColumns = ["parentTaskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("parentTaskId")]
)
data class SubtaskEntity(
    @PrimaryKey val id: String, val parentTaskId: String, val title: String,
    val estimatedMinutes: Int, val scheduledStartEpoch: Long?,
    val isCompleted: Boolean = false, val orderIndex: Int
)
