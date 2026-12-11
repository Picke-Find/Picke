package com.picke.presentation.ui.perspective.model

internal sealed interface PerspectiveMutation {

    sealed interface RequestFinished : PerspectiveMutation

    data object RequestFailed : RequestFinished

    data class BattleLoaded(
        val battle: PerspectiveBattleUiModel,
        val classSetting: PerspectiveClassSettingUiModel?,
        val myPerspective: PerspectiveUiModel?
    ) : PerspectiveMutation

    data object BattleLoadFailed : PerspectiveMutation

    data class MyPerspectiveLoaded(val myPerspective: PerspectiveUiModel?) : PerspectiveMutation

    data object PerspectiveLikeToggled : RequestFinished

    data object PerspectiveSubmitted : RequestFinished

    data class PerspectiveSubmitFailed(val dialog: PerspectiveDialog) : RequestFinished

    data class PerspectiveDeleted(val perspectiveId: Long) : RequestFinished

    data object PerspectiveReported : RequestFinished
}