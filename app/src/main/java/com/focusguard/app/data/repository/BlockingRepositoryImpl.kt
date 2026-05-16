package com.focusguard.app.data.repository

import com.focusguard.app.data.datastore.SettingsDataStore
import com.focusguard.app.data.local.dao.BlockRuleDao
import com.focusguard.app.data.mapper.*
import com.focusguard.app.domain.entity.*
import com.focusguard.app.domain.repository.BlockingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockingRepositoryImpl @Inject constructor(
    private val blockRuleDao: BlockRuleDao,
    private val settings: SettingsDataStore
) : BlockingRepository {
    private val sessions = ConcurrentHashMap<String, UnlockSession>()
    override fun observeBlockRules() = blockRuleDao.observeAll().map { it.map { e -> e.toDomain() } }
    override suspend fun getBlockRule(pkg: String) = blockRuleDao.getByPackage(pkg)?.toDomain()
    override suspend fun upsertBlockRule(rule: AppBlockRule) = runCatching { blockRuleDao.upsert(rule.toEntity()) }
    override suspend fun deleteBlockRule(pkg: String) = runCatching { blockRuleDao.deleteByPackage(pkg) }
    override suspend fun createUnlockSession(session: UnlockSession) {
        sessions[session.packageName] = session
        settings.saveUnlockExpiry(session.packageName, session.expiresAt.toEpochMilli())
    }
    override suspend fun getActiveUnlockSession(pkg: String): UnlockSession? {
        return sessions[pkg] ?: run {
            val exp = settings.getUnlockExpiry(pkg) ?: return null
            val expiry = Instant.ofEpochMilli(exp)
            if (Instant.now().isBefore(expiry)) UnlockSession(pkg, Instant.now(), expiry, BlockMode.NORMAL).also { sessions[pkg] = it } else null
        }
    }
    override suspend fun clearUnlockSession(pkg: String) { sessions.remove(pkg); settings.clearUnlockExpiry(pkg) }
    override fun observeGlobalBlockMode(): Flow<BlockMode> = settings.blockModeFlow.map { BlockMode.valueOf(it) }
    override suspend fun setGlobalBlockMode(mode: BlockMode) = settings.setBlockMode(mode.name)
    override suspend fun saveLastValidTimestamp(ms: Long) = settings.saveLastValidTimestamp(ms)
    override suspend fun getLastValidTimestamp() = settings.getLastValidTimestamp()
}
