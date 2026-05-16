package com.focusguard.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("fg_settings")

@Singleton
class SettingsDataStore @Inject constructor(@ApplicationContext private val ctx: Context) {
    companion object {
        private val KEY_BLOCK_MODE = stringPreferencesKey("block_mode")
        private val KEY_LAST_TS    = longPreferencesKey("last_valid_ts")
        private fun unlockKey(pkg: String) = longPreferencesKey("unlock_expiry_$pkg")
    }
    val blockModeFlow: Flow<String> = ctx.dataStore.data.map { it[KEY_BLOCK_MODE] ?: "NORMAL" }
    suspend fun setBlockMode(mode: String) { ctx.dataStore.edit { it[KEY_BLOCK_MODE] = mode } }
    suspend fun saveUnlockExpiry(pkg: String, ms: Long) { ctx.dataStore.edit { it[unlockKey(pkg)] = ms } }
    suspend fun getUnlockExpiry(pkg: String): Long? = ctx.dataStore.data.first()[unlockKey(pkg)]
    suspend fun clearUnlockExpiry(pkg: String) { ctx.dataStore.edit { it.remove(unlockKey(pkg)) } }
    suspend fun saveLastValidTimestamp(ms: Long) { ctx.dataStore.edit { it[KEY_LAST_TS] = ms } }
    suspend fun getLastValidTimestamp(): Long = ctx.dataStore.data.first()[KEY_LAST_TS] ?: System.currentTimeMillis()
}
