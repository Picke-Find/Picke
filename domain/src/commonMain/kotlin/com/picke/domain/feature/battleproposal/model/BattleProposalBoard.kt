package com.picke.domain.feature.battleproposal.model

data class BattleProposalBoard(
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