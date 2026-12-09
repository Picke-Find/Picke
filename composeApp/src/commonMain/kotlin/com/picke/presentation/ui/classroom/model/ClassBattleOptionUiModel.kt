package com.picke.presentation.ui.classroom.model

import com.picke.domain.feature.battle.model.BattleOptionBoard
import com.picke.domain.feature.classroom.model.ClassBattleRecommendationOptionBoard

data class ClassBattleOptionUiModel(
    val title: String,
    val representative: String,
    val imageUrl: String?
)

fun BattleOptionBoard.toClassBattleOptionUiModel(): ClassBattleOptionUiModel =
    ClassBattleOptionUiModel(
        title = title,
        representative = representative,
        imageUrl = imageUrl
    )

fun ClassBattleRecommendationOptionBoard.toClassBattleOptionUiModel(): ClassBattleOptionUiModel =
    ClassBattleOptionUiModel(
        title = title,
        representative = representative,
        imageUrl = imageUrl
    )