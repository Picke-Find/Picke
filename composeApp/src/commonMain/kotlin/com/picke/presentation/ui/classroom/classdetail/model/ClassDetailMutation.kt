package com.picke.presentation.ui.classroom.classdetail.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel

internal sealed interface ClassDetailMutation {

    data class ClassDetailLoaded(
        val classInfo: ClassDetailInfoUiModel,
        val battle: ClassBattleUiModel
    ) : ClassDetailMutation

    data object ClassDetailLoadFailed : ClassDetailMutation
}