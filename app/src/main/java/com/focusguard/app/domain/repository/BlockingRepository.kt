package com.focusguard.app.domain.repository

import com.focusguard.app.domain.entity.*
import kotlinx.coroutines.flow.Flow

interface BlockingRepository {
    fun observeBlockRules(): Flow<List<AppBlockRule>>
    suspend fun getBlockRule(packageName: String): AppBlockRule?
    suspend fun upsertBlockRule(rule: AppBlockRule): Result<Unit>
    suspend fun deleteBlockRule(packageName: String): Result<Unit>
    suspend fun createUnlockSession(session: UnlockSession)
    suspend fun getActiveUnlockSession(packageName: String): UnlockSession?
    suspend fun clearUnlockSession(packageName: String)
    fun observeGlobalBlockMode(): Flow<BlockMode>
    suspend fun setGlobalBlockMode(mode: BlockMode)
    suspend fun saveLastValidTimestamp(epochMillis: Long)
    suspend fun getLastValidTimestamp(): Long
}
