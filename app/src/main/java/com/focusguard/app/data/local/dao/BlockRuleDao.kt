package com.focusguard.app.data.local.dao

import androidx.room.*
import com.focusguard.app.data.local.entity.BlockRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockRuleDao {
    @Query("SELECT * FROM block_rules ORDER BY appName ASC")
    fun observeAll(): Flow<List<BlockRuleEntity>>

    @Query("SELECT * FROM block_rules WHERE packageName = :pkg LIMIT 1")
    suspend fun getByPackage(pkg: String): BlockRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: BlockRuleEntity)

    @Query("DELETE FROM block_rules WHERE packageName = :pkg")
    suspend fun deleteByPackage(pkg: String)
}
