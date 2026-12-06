package com.picke.presentation.ui.my.point.model

sealed interface PointUiAction {

    sealed interface StateOnly : PointUiAction

    sealed interface SideEffectOnly : PointUiAction

    data object BackClick : SideEffectOnly

    data object ProposalClick : StateOnly

    data object Refresh : PointUiAction

    data object ProposalConfirm : PointUiAction

    data object ProposalDismiss : StateOnly
}