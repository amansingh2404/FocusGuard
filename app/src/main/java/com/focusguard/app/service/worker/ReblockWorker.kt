package com.focusguard.app.service.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.focusguard.app.domain.repository.BlockingRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ReblockWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val blockingRepository: BlockingRepository
) : CoroutineWorker(context, workerParams) {
    override suspend fun doWork(): Result {
        val pkg         = inputData.getString(KEY_PACKAGE)       ?: return Result.failure()
        val expiryEpoch = inputData.getLong(KEY_EXPIRY_EPOCH, 0L)
        val now         = System.currentTimeMillis()
        val lastKnown   = blockingRepository.getLastValidTimestamp()
        // Anti-tamper: clock went backward
        if (now < lastKnown - 5_000L) { blockingRepository.clearUnlockSession(pkg); return Result.success() }
        return if (now >= expiryEpoch) {
            blockingRepository.clearUnlockSession(pkg)
            blockingRepository.saveLastValidTimestamp(now)
            Result.success()
        } else Result.retry()
    }
    companion object {
        const val KEY_PACKAGE      = "key_package"
        const val KEY_EXPIRY_EPOCH = "key_expiry_epoch"
    }
}
