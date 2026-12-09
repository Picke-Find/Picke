package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel

internal sealed interface ClassCreateMutation {

    sealed interface RequestFinished : ClassCreateMutation

    data class RequestFailed(val dialog: ClassCreateDialog) : RequestFinished

    data class BattlesLoaded(val battles: List<ClassBattleUiModel>) : RequestFinished
}