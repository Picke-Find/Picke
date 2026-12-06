package com.picke.domain.feature.battleproposal.repository

import com.picke.domain.feature.battleproposal.model.BattleProposalBoard

interface BattleProposalRepository {
    suspend fun submitBattleProposal(
        category: String,
        topic: String,
        positionA: String,
        positionB: String,
        description: String
    ): Result<BattleProposalBoard>
}