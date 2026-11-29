package com.picke.data.feature.vote.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.vote.datasource.VoteApi
import com.picke.data.feature.vote.model.VoteRequestDto
import com.picke.domain.common.model.BattleTarget
import com.picke.domain.feature.vote.model.MyVoteBoard
import com.picke.domain.feature.vote.model.VoteStatsBoard
import com.picke.domain.feature.vote.repository.VoteRepository

private const val VOTE_STATS_NOT_MIGRATED = "투표 결과 화면을 옮길 때 구현"
private const val MY_VOTE_NOT_MIGRATED = "Mixpanel 투표 이벤트를 옮길 때 구현"

internal class VoteRepositoryImpl(
    private val voteApi: VoteApi
) : VoteRepository {

    override suspend fun getVoteStats(target: BattleTarget): Result<VoteStatsBoard> =
        TODO(VOTE_STATS_NOT_MIGRATED)

    override suspend fun getMyVoteHistory(target: BattleTarget): Result<MyVoteBoard> =
        TODO(MY_VOTE_NOT_MIGRATED)

    override suspend fun submitPreVote(battleId: Long, optionId: Long): Result<Boolean> = apiCall {
        voteApi.submitPreVote(battleId, VoteRequestDto(optionId))
            .toResult("사전 투표를 하지 못했습니다.")
            .map { true }
    }

    override suspend fun submitPostVote(battleId: Long, optionId: Long): Result<Boolean> = apiCall {
        voteApi.submitPostVote(battleId, VoteRequestDto(optionId))
            .toResult("최종 투표를 하지 못했습니다.")
            .map { true }
    }
}