package com.focusguard.app.domain.usecase.blocking

import com.focusguard.app.common.TimeProvider
import com.focusguard.app.domain.entity.*
import com.focusguard.app.domain.repository.*
import kotlinx.coroutines.flow.first
import java.io.Serializable
import javax.inject.Inject

sealed class BlockingAction : Serializable {
    object Allow : BlockingAction()
    data class ShowNormalOverlay(val quotes: List<String>, val unlockDurationMinutes: Int) : BlockingAction()
    data class ShowModerateOverlay(val waitMinutes: Int, val unlockDurationMinutes: Int) : BlockingAction()
    data class ShowStrictOverlay(val pendingTasks: List<Task>, val message: String) : BlockingAction()
}

class HandleAppOpenedUseCase @Inject constructor(
    private val blockingRepository: BlockingRepository,
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider
) {
    suspend operator fun invoke(packageName: String): BlockingAction {
        val rule = blockingRepository.getBlockRule(packageName) ?: return BlockingAction.Allow
        if (!rule.isEnabled) return BlockingAction.Allow

        val session = blockingRepository.getActiveUnlockSession(packageName)
        if (session != null && timeProvider.now().isBefore(session.expiresAt)) return BlockingAction.Allow

        val lastKnown = blockingRepository.getLastValidTimestamp()
        val now = timeProvider.nowMillis()
        if (now < lastKnown - CLOCK_SKEW_TOLERANCE_MS) return buildStrictAction()
        blockingRepository.saveLastValidTimestamp(now)

        return when (rule.blockMode) {
            BlockMode.NORMAL   -> BlockingAction.ShowNormalOverlay(QUOTES.shuffled().take(3), 5)
            BlockMode.MODERATE -> BlockingAction.ShowModerateOverlay((15..35).random(), 5)
            BlockMode.STRICT   -> buildStrictAction()
        }
    }

    private suspend fun buildStrictAction(): BlockingAction {
        val pending = taskRepository.observeTasksByStatus(TaskStatus.PENDING).first()
        return BlockingAction.ShowStrictOverlay(pending, "Complete your tasks. Apps unlock after scheduled completion.")
    }

    companion object {
        private const val CLOCK_SKEW_TOLERANCE_MS = 5_000L
        val QUOTES = listOf(
            "The secret of getting ahead is getting started. — Mark Twain",
            "Focus on being productive instead of busy. — Tim Ferriss",
            "It always seems impossible until it's done. — Nelson Mandela",
            "Don't watch the clock; do what it does. Keep going.",
            "The future depends on what you do today. — Mahatma Gandhi",
            "You don't have to be great to start, but you have to start to be great.",
            "Action is the foundational key to all success. — Pablo Picasso"
        )
    }
}
