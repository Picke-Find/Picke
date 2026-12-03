package com.picke.data.feature.explore.model

import com.picke.data.common.error.mapItemOrNull
import com.picke.data.common.error.requireField
import com.picke.domain.feature.explore.model.ExploreItemBoard
import com.picke.domain.feature.explore.model.ExplorePageBoard
import com.picke.domain.feature.explore.model.ExploreTagBoard
import kotlinx.serialization.Serializable

@Serializable
data class ExploreTagDto(
    val tagId: Long,
    val name: String,
    val type: String
)

@Serializable
data class ExploreItemDto(
    val battleId: Long,
    val thumbnailUrl: String?,
    val title: String,
    val summary: String?,
    val tags: List<ExploreTagDto>,
    val audioDuration: Int?,
    val viewCount: Int?
)

@Serializable
data class ExplorePageResponseDto(
    val items: List<ExploreItemDto>,
    val nextOffset: Int?,
    val hasNext: Boolean
)

fun ExplorePageResponseDto.toDomainModel(): ExplorePageBoard =
    ExplorePageBoard(
        items = items.mapNotNull { item -> mapItemOrNull { item.toDomainModel() } },
        nextCursor = nextOffset?.toString(),
        hasNext = hasNext
    )

private fun ExploreItemDto.toDomainModel(): ExploreItemBoard =
    ExploreItemBoard(
        battleId = battleId,
        thumbnailUrl = thumbnailUrl.requireField("ExploreItemDto.thumbnailUrl"),
        title = title,
        summary = summary.requireField("ExploreItemDto.summary"),
        tags = tags.map { it.toDomainModel() },
        audioDuration = audioDuration.requireField("ExploreItemDto.audioDuration"),
        viewCount = viewCount.requireField("ExploreItemDto.viewCount")
    )

private fun ExploreTagDto.toDomainModel(): ExploreTagBoard =
    ExploreTagBoard(
        tagId = tagId,
        name = name,
        type = type
    )