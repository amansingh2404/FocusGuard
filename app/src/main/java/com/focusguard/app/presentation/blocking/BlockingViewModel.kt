package com.focusguard.app.presentation.blocking

import android.content.Intent
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusguard.app.BuildConfig
import com.focusguard.app.domain.entity.*
import com.focusguard.app.domain.repository.BlockingRepository
import com.focusguard.app.domain.usecase.blocking.UpsertBlockRuleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class InstalledAppUi(val packageName: String, val appName: String)

@HiltViewModel
class BlockingViewModel @Inject constructor(
    private val blockingRepository: BlockingRepository,
    private val upsertBlockRuleUseCase: UpsertBlockRuleUseCase,
    private val packageManager: PackageManager
) : ViewModel() {
    val blockRules = blockingRepository.observeBlockRules().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val blockMode  = blockingRepository.observeGlobalBlockMode().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BlockMode.NORMAL)
    fun getInstalledApps(): List<InstalledAppUi> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.GET_META_DATA)
            .map { InstalledAppUi(it.activityInfo.packageName, it.loadLabel(packageManager).toString()) }
            .filter { it.packageName != BuildConfig.APPLICATION_ID }.sortedBy { it.appName }
    }
    fun toggleAppBlock(pkg: String, appName: String, enable: Boolean) {
        viewModelScope.launch {
            val existing = blockRules.value.find { it.packageName == pkg }
            upsertBlockRuleUseCase(AppBlockRule(existing?.id ?: UUID.randomUUID().toString(), pkg, appName, enable, blockMode.value))
        }
    }
    fun setGlobalMode(mode: BlockMode) { viewModelScope.launch { blockingRepository.setGlobalBlockMode(mode) } }
}
