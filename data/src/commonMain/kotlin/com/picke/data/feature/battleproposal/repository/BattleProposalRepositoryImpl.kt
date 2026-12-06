package com.picke.data.feature.battleproposal.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.battleproposal.datasource.BattleProposalApi
import com.picke.data.feature.battleproposal.model.BattleProposalRequestDto
import com.picke.data.feature.battleproposal.model.toDomainModel
import com.picke.domain.feature.battleproposal.model.BattleProposalBoard
import com.picke.domain.feature.battleproposal.repository.BattleProposalRepository

internal class BattleProposalRepositoryImpl(
    private val battleProposalApi: BattleProposalApi
) : BattleProposalRepository {

    override suspend fun submitBattleProposal(
        category: String,
        topic: String,
        positionA: String,
        positionB: String,
        description: String
    ): Result<BattleProposalBoard> = apiCall {
        val request = BattleProposalRequestDto(
            category = category,
            topic = topic,
            positionA = positionA,
            positionB = positionB,
            description = description
        )
        battleProposalApi.submitBattleProposal(request)
            .toResult("주제를 제안하지 못했습니다.")
            .map { it.toDomainModel() }
    }
}