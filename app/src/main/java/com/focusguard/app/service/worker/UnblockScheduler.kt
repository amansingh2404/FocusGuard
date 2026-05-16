package com.focusguard.app.service.worker

import androidx.work.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnblockScheduler @Inject constructor(private val workManager: WorkManager) {
    fun scheduleReblock(packageName: String, delayMinutes: Long) {
        val expiryEpoch = System.currentTimeMillis() + delayMinutes * 60_000L
        val request = OneTimeWorkRequestBuilder<ReblockWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .setInputData(workDataOf(ReblockWorker.KEY_PACKAGE to packageName, ReblockWorker.KEY_EXPIRY_EPOCH to expiryEpoch))
            .addTag("reblock_$packageName").build()
        workManager.enqueueUniqueWork("reblock_$packageName", ExistingWorkPolicy.REPLACE, request)
    }
    fun cancelReblock(packageName: String) = workManager.cancelUniqueWork("reblock_$packageName")
}
