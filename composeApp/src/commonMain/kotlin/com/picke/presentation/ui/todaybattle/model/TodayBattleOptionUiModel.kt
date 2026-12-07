package com.picke.presentation.ui.todaybattle.model

import com.picke.domain.feature.todaybattle.model.TodayBattleOption

data class TodayBattleOptionUiModel(
    val optionId: Long,
    val title: String,
    val representative: String,
    val stance: String
)

fun TodayBattleOption.toUiModel(): TodayBattleOptionUiModel = TodayBattleOptionUiModel(
    optionId = optionId,
    title = title,
    representative = representative,
    stance = stance
)