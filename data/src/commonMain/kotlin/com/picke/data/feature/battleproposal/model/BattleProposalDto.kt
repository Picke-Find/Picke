package com.picke.data.feature.battleproposal.model

import com.picke.domain.feature.battleproposal.model.BattleProposalBoard
import kotlinx.serialization.Serializable

@Serializable
data class BattleProposalRequestDto(
    val category: String,
    val topic: String,
    val positionA: String,
    val positionB: String,
    val description: String
)

@Serializable
data class BattleProposalResponseDto(
    val id: Long,
    val userId: Long,
    val nickname: String?,
    val category: String,
    val topic: String,
    val positionA: String,
    val positionB: String,
    val description: String?,
    val status: String,
    val createdAt: String
)

fun BattleProposalResponseDto.toDomainModel(): BattleProposalBoard =
    BattleProposalBoard(
        id = id,
        userId = userId,
        nickname = nickname,
        category = category,
        topic = topic,
        positionA = positionA,
        positionB = positionB,
        description = description,
        status = status,
        createdAt = createdAt
    )