package com.focusguard.app.domain.entity

import java.io.Serializable
import java.time.Instant

data class AppBlockRule(
    val id: String, val packageName: String, val appName: String,
    val isEnabled: Boolean, val blockMode: BlockMode
)
enum class BlockMode { NORMAL, MODERATE, STRICT }

data class UnlockSession(
    val packageName: String, val unlockedAt: Instant,
    val expiresAt: Instant, val mode: BlockMode
) : Serializable
