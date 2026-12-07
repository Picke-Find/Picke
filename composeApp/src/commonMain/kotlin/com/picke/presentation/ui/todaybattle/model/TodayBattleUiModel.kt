package com.picke.presentation.ui.todaybattle.model

import com.picke.domain.feature.todaybattle.model.TodayBattleItem

data class TodayBattleUiModel(
    val battleId: Long,
    val title: String,
    val summary: String,
    val thumbnailUrl: String?,
    val audioDuration: Int,
    val tags: List<String>,
    val options: List<TodayBattleOptionUiModel>
)

fun TodayBattleItem.toUiModel(): TodayBattleUiModel = TodayBattleUiModel(
    battleId = battleId,
    title = title,
    summary = summary,
    thumbnailUrl = thumbnailUrl,
    audioDuration = audioDuration,
    tags = tags.map { it.name },
    options = options.map { it.toUiModel() }
)