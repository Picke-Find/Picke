package com.picke.data.feature.perspective.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.model.toUnitResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.perspective.datasource.PerspectiveApi
import com.picke.data.feature.perspective.model.PerspectiveRequestDto
import com.picke.data.feature.perspective.model.toDomainModel
import com.picke.domain.common.model.BattleTarget
import com.picke.domain.feature.perspective.model.MyPerspectiveBoard
import com.picke.domain.feature.perspective.model.PerspectiveDetailBoard
import com.picke.domain.feature.perspective.model.PerspectiveLikeCountBoard
import com.picke.domain.feature.perspective.model.PerspectiveLikeToggleBoard
import com.picke.domain.feature.perspective.model.PerspectivePage
import com.picke.domain.feature.perspective.model.PerspectiveStatusBoard
import com.picke.domain.feature.perspective.model.PerspectiveUpdateBoard
import com.picke.domain.feature.perspective.model.WeeklyBestPerspectiveBoard
import com.picke.domain.feature.perspective.repository.PerspectiveRepository

private const val PERSPECTIVE_NOT_MIGRATED = "관점 화면을 옮길 때 구현"
private const val CLASS_PERSPECTIVE_NOT_MIGRATED = "클래스 화면을 옮길 때 구현"

internal class PerspectiveRepositoryImpl(
    private val perspectiveApi: PerspectiveApi
) : PerspectiveRepository {

    override suspend fun getPerspectives(
        target: BattleTarget,
        cursor: String?,
        size: Int,
        optionId: Long?,
        sort: String
    ): Result<PerspectivePage> = apiCall {
        val response = when (target) {
            is BattleTarget.General -> {
                perspectiveApi.getPerspectives(
                    battleId = target.battleId,
                    cursor = cursor,
                    size = size,
                    optionId = optionId,
                    sort = sort
                )
            }

            is BattleTarget.Class -> {
                perspectiveApi.getClassPerspectives(
                    classId = target.classId,
                    cursor = cursor,
                    size = size,
                    optionId = optionId,
                    sort = sort
                )
            }
        }
        response
            .toResult("관점 목록을 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun getMyPerspectives(target: BattleTarget): Result<List<MyPerspectiveBoard>> =
        apiCall {
            val response = when (target) {
                is BattleTarget.General -> perspectiveApi.getMyPerspectives(target.battleId)

                is BattleTarget.Class -> perspectiveApi.getClassMyPerspectives(target.classId)
            }
            response
                .toResult("내 관점을 불러오지 못했습니다.")
                .map { myPerspectives -> myPerspectives.map { it.toDomainModel() } }
        }

    override suspend fun getPerspective(perspectiveId: Long): Result<PerspectiveDetailBoard> =
        apiCall {
            perspectiveApi.getPerspective(perspectiveId)
                .toResult("관점을 불러오지 못했습니다.")
                .map { it.toDomainModel() }
        }

    override suspend fun getPerspectiveLikeCount(perspectiveId: Long): Result<PerspectiveLikeCountBoard> =
        TODO(PERSPECTIVE_NOT_MIGRATED)

    override suspend fun getWeeklyBestPerspectives(): Result<WeeklyBestPerspectiveBoard> = apiCall {
        perspectiveApi.getWeeklyBestPerspectives()
            .toResult("주간 베스트 관점을 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun createPerspective(
        target: BattleTarget,
        content: String
    ): Result<PerspectiveStatusBoard> = apiCall {
        val response = when (target) {
            is BattleTarget.General -> {
                perspectiveApi.createPerspective(target.battleId, PerspectiveRequestDto(content))
            }

            is BattleTarget.Class -> TODO(CLASS_PERSPECTIVE_NOT_MIGRATED)
        }
        response
            .toResult("관점을 작성하지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun updatePerspective(
        perspectiveId: Long,
        content: String
    ): Result<PerspectiveUpdateBoard> = apiCall {
        perspectiveApi.updatePerspective(perspectiveId, PerspectiveRequestDto(content))
            .toResult("관점을 수정하지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun deletePerspective(perspectiveId: Long): Result<Unit> = apiCall {
        perspectiveApi.deletePerspective(perspectiveId)
            .toUnitResult("관점을 삭제하지 못했습니다.")
    }

    override suspend fun retryModeration(perspectiveId: Long): Result<Unit> =
        TODO(PERSPECTIVE_NOT_MIGRATED)

    override suspend fun likePerspective(perspectiveId: Long): Result<PerspectiveLikeToggleBoard> =
        apiCall {
            perspectiveApi.likePerspective(perspectiveId)
                .toResult("좋아요를 등록하지 못했습니다.")
                .map { it.toDomainModel() }
        }

    override suspend fun unlikePerspective(perspectiveId: Long): Result<PerspectiveLikeToggleBoard> =
        apiCall {
            perspectiveApi.unlikePerspective(perspectiveId)
                .toResult("좋아요를 취소하지 못했습니다.")
                .map { it.toDomainModel() }
        }

    override suspend fun reportPerspective(perspectiveId: Long): Result<Unit> = apiCall {
        perspectiveApi.reportPerspective(perspectiveId)
            .toUnitResult("관점을 신고하지 못했습니다.")
    }
}