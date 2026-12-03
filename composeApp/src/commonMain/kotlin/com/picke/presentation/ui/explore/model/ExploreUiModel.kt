package com.picke.presentation.ui.explore.model

import com.picke.domain.feature.explore.model.ExploreItemBoard
import com.picke.presentation.util.formatCount
import com.picke.presentation.util.formatMinutes

data class ExploreUiModel(
    val battleId: Long,
    val thumbnailUrl: String,
    val title: String,
    val summary: String,
    val tags: List<String>,
    val audioMinutesText: String,
    val viewCountText: String
)

fun ExploreItemBoard.toUiModel(): ExploreUiModel =
    ExploreUiModel(
        battleId = battleId,
        thumbnailUrl = thumbnailUrl,
        title = title,
        summary = summary,
        tags = tags.map { it.name },
        audioMinutesText = formatMinutes(audioDuration),
        viewCountText = formatCount(viewCount)
    )