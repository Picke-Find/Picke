package com.picke.presentation.ui.classroom.model

import com.picke.domain.feature.classroom.model.ClassBattleDetailBoard
import com.picke.domain.feature.classroom.model.ClassBattleRecommendationBoard

private const val SECONDS_PER_MINUTE = 60

data class ClassBattleUiModel(
    val battleId: Long,
    val tag: String?,
    val title: String,
    val description: String,
    val durationMinutes: Int?,
    val thumbnailUrl: String?,
    val isAiQuestion: Boolean,
    val options: List<ClassBattleOptionUiModel>
)

fun ClassBattleDetailBoard.toUiModel(battleType: ClassBattleType): ClassBattleUiModel {
    val battleInfo = battle.battleInfo
    val roundedUpSeconds = battleInfo.audioDuration + SECONDS_PER_MINUTE - 1
    val durationMinutes = roundedUpSeconds / SECONDS_PER_MINUTE
    val isAiQuestion = battleType.isAiBattle
    val hasDuration = !isAiQuestion && durationMinutes > 0

    return ClassBattleUiModel(
        battleId = battleInfo.battleId.toLongOrNull() ?: 0L,
        tag = battle.categoryTags.firstOrNull()?.name,
        title = battleInfo.title,
        description = battleInfo.summary,
        durationMinutes = if (hasDuration) durationMinutes else null,
        thumbnailUrl = battleInfo.thumbnailUrl,
        isAiQuestion = isAiQuestion,
        options = battleInfo.options.map { it.toClassBattleOptionUiModel() }
    )
}

fun ClassBattleRecommendationBoard.toUiModel(): ClassBattleUiModel {
    val durationMinutes = audioDuration?.let { seconds ->
        val roundedUpSeconds = seconds + SECONDS_PER_MINUTE - 1
        roundedUpSeconds / SECONDS_PER_MINUTE
    }

    return ClassBattleUiModel(
        battleId = battleId,
        tag = category.ifBlank { null },
        title = title,
        description = summary,
        durationMinutes = if (durationMinutes == 0) null else durationMinutes,
        thumbnailUrl = thumbnailUrl,
        isAiQuestion = false,
        options = options.map { it.toClassBattleOptionUiModel() }
    )
}