package com.focusguard.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "block_rules")
data class BlockRuleEntity(
    @PrimaryKey val packageName: String, val id: String,
    val appName: String, val isEnabled: Boolean, val blockMode: String
)
