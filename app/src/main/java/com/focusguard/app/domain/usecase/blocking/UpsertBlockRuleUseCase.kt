package com.focusguard.app.domain.usecase.blocking

import com.focusguard.app.domain.entity.AppBlockRule
import com.focusguard.app.domain.repository.BlockingRepository
import javax.inject.Inject

class UpsertBlockRuleUseCase @Inject constructor(private val repo: BlockingRepository) {
    suspend operator fun invoke(rule: AppBlockRule): Result<Unit> = repo.upsertBlockRule(rule)
}
