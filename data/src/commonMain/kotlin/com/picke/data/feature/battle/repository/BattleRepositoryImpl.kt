package com.picke.data.feature.battle.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.battle.datasource.BattleApi
import com.picke.data.feature.battle.model.toDomainModel
import com.picke.domain.feature.battle.model.BattleDetailBoard
import com.picke.domain.feature.battle.model.BattleStatusBoard
import com.picke.domain.feature.battle.repository.BattleRepository

private const val BATTLE_STATUS_NOT_MIGRATED = "배틀 진입 화면을 옮길 때 구현"

internal class BattleRepositoryImpl(
    private val battleApi: BattleApi
) : BattleRepository {

    override suspend fun getBattleDetail(battleId: Long): Result<BattleDetailBoard> = apiCall {
        battleApi.getBattleDetail(battleId)
            .toResult("배틀 상세 정보를 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun getBattleStatus(battleId: Long): Result<BattleStatusBoard> =
        TODO(BATTLE_STATUS_NOT_MIGRATED)
}