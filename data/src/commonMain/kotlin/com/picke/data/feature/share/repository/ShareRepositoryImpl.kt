package com.picke.data.feature.share.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.mypage.model.toDomainModel
import com.picke.data.feature.share.datasource.ShareApi
import com.picke.data.feature.share.model.toDomainModel
import com.picke.domain.feature.mypage.model.PhilosopherTypeBoard
import com.picke.domain.feature.share.model.ShareKey
import com.picke.domain.feature.share.model.ShareUrl
import com.picke.domain.feature.share.repository.ShareRepository

private const val PHILOSOPHER_TYPE_SHARE_NOT_MIGRATED = "철학자 유형 화면을 옮길 때 구현"

internal class ShareRepositoryImpl(
    private val shareApi: ShareApi
) : ShareRepository {

    override suspend fun getReportShareLink(reportId: Int): Result<ShareUrl> =
        TODO(PHILOSOPHER_TYPE_SHARE_NOT_MIGRATED)

    override suspend fun getBattleShareLink(battleId: Int): Result<ShareUrl> = apiCall {
        shareApi.getBattleShareLink(battleId)
            .toResult("배틀 공유 링크를 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun getPhilosopherTypeShareKey(): Result<ShareKey> = apiCall {
        shareApi.getPhilosopherTypeShareKey()
            .toResult("철학자 유형 공유 키를 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun getSharedPhilosopherType(shareKey: String): Result<PhilosopherTypeBoard> =
        apiCall {
            shareApi.getSharedPhilosopherType(shareKey)
                .toResult("다른 사용자의 철학자 유형을 불러오지 못했습니다.")
                .map { it.toDomainModel() }
        }
}