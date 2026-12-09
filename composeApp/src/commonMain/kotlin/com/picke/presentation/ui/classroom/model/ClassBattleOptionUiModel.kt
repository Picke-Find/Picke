package com.picke.presentation.ui.classroom.model

import com.picke.domain.feature.battle.model.BattleOptionBoard
import com.picke.domain.feature.classroom.model.ClassBattleRecommendationOptionBoard
import com.picke.domain.feature.classroom.model.ClassTopicOptionBoard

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

fun ClassTopicOptionBoard.toClassBattleOptionUiModel(): ClassBattleOptionUiModel =
    ClassBattleOptionUiModel(
        title = label,
        representative = rationale,
        imageUrl = philosopherImageUrl
    )