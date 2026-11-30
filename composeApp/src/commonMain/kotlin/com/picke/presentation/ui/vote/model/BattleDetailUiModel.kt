package com.picke.presentation.ui.vote.model

import com.picke.domain.feature.battle.model.BattleDetailBoard

data class BattleDetailUiModel(
    val title: String,
    val summary: String,
    val description: String,
    val thumbnailUrl: String?,
    val tags: List<String>,
    val options: List<BattleOptionUiModel>
)

fun BattleDetailBoard.toUiModel(): BattleDetailUiModel = BattleDetailUiModel(
    title = battleInfo.title,
    summary = battleInfo.summary,
    description = description,
    thumbnailUrl = battleInfo.thumbnailUrl,
    tags = battleInfo.tags.map { it.name },
    options = battleInfo.options.map { it.toUiModel() }
)