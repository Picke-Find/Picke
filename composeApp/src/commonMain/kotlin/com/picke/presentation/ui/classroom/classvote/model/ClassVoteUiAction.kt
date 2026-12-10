package com.picke.presentation.ui.classroom.classvote.model

sealed interface ClassVoteUiAction {

    sealed interface StateOnly : ClassVoteUiAction

    sealed interface SideEffectOnly : ClassVoteUiAction

    data object BackClick : SideEffectOnly

    data class OptionSelect(val optionId: Long) : StateOnly

    data object SubmitClick : ClassVoteUiAction

    data object ResultClick : SideEffectOnly
}