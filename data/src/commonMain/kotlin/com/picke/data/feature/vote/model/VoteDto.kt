package com.picke.data.feature.vote.model

import com.picke.domain.feature.vote.model.MyVoteBoard
import com.picke.domain.feature.vote.model.VoteStatsBoard
import com.picke.domain.feature.vote.model.VoteStatsOptionBoard
import com.picke.domain.feature.vote.model.VotedOptionBoard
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

@Serializable
data class VoteStatsDto(
    val options: List<VoteStatsOptionDto>,
    val totalCount: Int,
    val updatedAt: String?
)

@Serializable
data class VoteStatsOptionDto(
    val optionId: Long,
    val title: String,
    val imageUrl: String?,
    val voteCount: Int,
    val ratio: Float
)

@Serializable
data class MyVoteResponseDto(
    val battleTitle: String,
    val preVote: VotedOptionDto?,
    val postVote: VotedOptionDto?,
    val status: String,
    val opinionChanged: Boolean
)

@Serializable
data class VotedOptionDto(
    val optionId: Long,
    val title: String
)

fun VoteStatsDto.toDomainModel(): VoteStatsBoard = VoteStatsBoard(
    totalCount = totalCount,
    updatedAt = updatedAt,
    options = options.map { it.toDomainModel() }
)

private fun VoteStatsOptionDto.toDomainModel(): VoteStatsOptionBoard = VoteStatsOptionBoard(
    optionId = optionId,
    title = title,
    imageUrl = imageUrl,
    voteCount = voteCount,
    ratio = ratio
)

fun MyVoteResponseDto.toDomainModel(): MyVoteBoard = MyVoteBoard(
    battleTitle = battleTitle,
    preVote = preVote?.toDomainModel(),
    postVote = postVote?.toDomainModel(),
    status = status,
    opinionChanged = opinionChanged
)

private fun VotedOptionDto.toDomainModel(): VotedOptionBoard = VotedOptionBoard(
    optionId = optionId,
    title = title
)