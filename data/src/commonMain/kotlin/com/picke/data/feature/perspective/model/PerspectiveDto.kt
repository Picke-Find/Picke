package com.picke.data.feature.perspective.model

import com.picke.domain.feature.perspective.model.WeeklyBestPerspectiveBoard
import com.picke.domain.feature.perspective.model.WeeklyBestPerspectiveItemBoard
import kotlinx.serialization.Serializable

@Serializable
data class WeeklyBestPerspectiveResponseDto(
    val weekStart: String,
    val weekEnd: String,
    val items: List<WeeklyBestPerspectiveItemDto>
)

@Serializable
data class WeeklyBestPerspectiveItemDto(
    val perspectiveId: Long,
    val battleId: Long,
    val battleTitle: String,
    val content: String,
    val likeCount: Long,
    val participated: Boolean
)

fun WeeklyBestPerspectiveResponseDto.toDomainModel(): WeeklyBestPerspectiveBoard =
    WeeklyBestPerspectiveBoard(
        weekStart = weekStart,
        weekEnd = weekEnd,
        items = items.map { it.toDomainModel() }
    )

private fun WeeklyBestPerspectiveItemDto.toDomainModel(): WeeklyBestPerspectiveItemBoard =
    WeeklyBestPerspectiveItemBoard(
        perspectiveId = perspectiveId,
        battleId = battleId,
        battleTitle = battleTitle,
        content = content,
        likeCount = likeCount,
        participated = participated
    )