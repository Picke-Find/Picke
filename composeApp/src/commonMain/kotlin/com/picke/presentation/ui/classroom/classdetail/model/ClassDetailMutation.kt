package com.picke.presentation.ui.classroom.classdetail.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import kotlinx.datetime.LocalDateTime

internal sealed interface ClassDetailMutation {

    sealed interface RequestFinished : ClassDetailMutation

    data object RequestFailed : RequestFinished

    data class ClassDetailLoaded(
        val classInfo: ClassDetailInfoUiModel,
        val battle: ClassBattleUiModel
    ) : ClassDetailMutation

    data object ClassDetailLoadFailed : ClassDetailMutation

    data object BattleStepLoaded : RequestFinished

    data object MemberRemoved : ClassDetailMutation

    data class ClassUpdated(
        val title: String,
        val deadline: LocalDateTime?
    ) : ClassDetailMutation
}