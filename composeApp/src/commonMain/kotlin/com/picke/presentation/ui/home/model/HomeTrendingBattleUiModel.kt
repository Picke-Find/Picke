package com.picke.presentation.ui.home.model

import com.picke.domain.feature.home.model.HomeTrendingBattleBoard
import com.picke.presentation.util.formatCount
import com.picke.presentation.util.formatMinutes

data class HomeTrendingBattleUiModel(
    val battleId: Long,
    val thumbnailUrl: String,
    val title: String,
    val tags: List<String>,
    val audioMinutesText: String,
    val viewCountText: String
)

fun HomeTrendingBattleBoard.toUiModel(): HomeTrendingBattleUiModel =
    HomeTrendingBattleUiModel(
        battleId = battleId,
        thumbnailUrl = thumbnailUrl,
        title = title,
        tags = tags,
        audioMinutesText = formatMinutes(audioDuration),
        viewCountText = formatCount(viewCount)
    )