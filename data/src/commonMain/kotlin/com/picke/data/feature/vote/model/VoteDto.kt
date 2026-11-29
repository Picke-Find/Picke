package com.picke.data.feature.vote.model

import kotlinx.serialization.Serializable

@Serializable
data class VoteRequestDto(
    val optionId: Long
)

@Serializable
data class VoteResponseDto(
    val voteId: Long,
    val status: String
)