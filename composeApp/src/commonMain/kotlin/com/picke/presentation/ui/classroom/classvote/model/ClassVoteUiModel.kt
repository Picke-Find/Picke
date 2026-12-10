package com.picke.presentation.ui.classroom.classvote.model

import com.picke.domain.feature.classroom.model.ClassBattleDetailBoard
import com.picke.domain.feature.classroom.model.ClassDetailBoard
import com.picke.presentation.ui.classroom.model.ClassBattleType
import com.picke.presentation.ui.vote.model.BattleDetailUiModel
import com.picke.presentation.ui.vote.model.toUiModel
import com.picke.presentation.util.parseServerLocalDateTime
import kotlinx.datetime.LocalDateTime

data class ClassVoteUiModel(
    val battleId: Long,
    val className: String,
    val deadline: LocalDateTime?,
    val isAiBattle: Boolean,
    val battleDetail: BattleDetailUiModel
)

fun ClassBattleDetailBoard.toClassVoteUiModel(classDetail: ClassDetailBoard): ClassVoteUiModel =
    ClassVoteUiModel(
        battleId = classDetail.battleId,
        className = classDetail.name,
        deadline = parseServerLocalDateTime(closeAt),
        isAiBattle = ClassBattleType.from(classDetail.battleType).isAiBattle,
        battleDetail = battle.toUiModel()
    )