package com.picke.domain.feature.battleproposal.usecase

import com.picke.domain.common.exception.ApiErrorCode
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.battleproposal.repository.BattleProposalRepository

sealed class SubmitBattleProposalResult {
    data class Success(val proposalId: Long) : SubmitBattleProposalResult()
    data object NotEnoughPoints : SubmitBattleProposalResult()
}

class SubmitBattleProposalUseCase(
    private val battleProposalRepository: BattleProposalRepository
) {
    suspend operator fun invoke(
        category: String,
        topic: String,
        stanceA: String,
        stanceB: String,
        description: String
    ): Result<SubmitBattleProposalResult> {
        return battleProposalRepository.submitBattleProposal(
            category = category,
            topic = topic,
            positionA = stanceA,
            positionB = stanceB,
            description = description
        )
            .map { SubmitBattleProposalResult.Success(it.id) as SubmitBattleProposalResult }
            .recoverCatching { error ->
                if ((error as? ApiErrorException)?.code == ApiErrorCode.CREDIT_400_INSUFFICIENT) {
                    SubmitBattleProposalResult.NotEnoughPoints
                } else {
                    throw error
                }
            }
    }
}