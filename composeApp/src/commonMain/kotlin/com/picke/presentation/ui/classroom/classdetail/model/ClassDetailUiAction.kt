package com.picke.presentation.ui.classroom.classdetail.model

sealed interface ClassDetailUiAction {

    sealed interface StateOnly : ClassDetailUiAction

    sealed interface SideEffectOnly : ClassDetailUiAction

    data object BackClick : SideEffectOnly

    data object MoreClick : StateOnly

    data object ManageDeleteClick : StateOnly

    data object ManageSheetDismiss : StateOnly

    data object DeleteConfirm : ClassDetailUiAction

    data object DeleteDialogDismiss : StateOnly
}