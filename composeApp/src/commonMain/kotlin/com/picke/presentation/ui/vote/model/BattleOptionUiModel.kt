package com.picke.presentation.ui.vote.model

import com.picke.domain.feature.battle.model.BattleOptionBoard

data class BattleOptionUiModel(
    val optionId: Long,
    val title: String,
    val representative: String,
    val imageUrl: String?
)

fun BattleOptionBoard.toUiModel(): BattleOptionUiModel = BattleOptionUiModel(
    optionId = optionId.toLong(),
    title = title,
    representative = representative,
    imageUrl = imageUrl
)