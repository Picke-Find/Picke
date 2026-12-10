package com.picke.presentation.ui.classroom.classdebate.model

sealed interface ClassDebateUiAction {

    sealed interface StateOnly : ClassDebateUiAction

    sealed interface SideEffectOnly : ClassDebateUiAction

    data object BackClick : SideEffectOnly

    data object RetryClick : ClassDebateUiAction

    data class SendClick(val content: String) : ClassDebateUiAction

    data object FinalVoteClick : SideEffectOnly

    data object FinalVoteConfirm : ClassDebateUiAction

    data object FinalVoteDialogDismiss : StateOnly
}