package com.picke.presentation.ui.vote.model

sealed interface VoteUiAction {

    sealed interface StateOnly : VoteUiAction

    sealed interface SideEffectOnly : VoteUiAction

    data object BackClick : SideEffectOnly

    data class OptionSelect(val optionId: Long) : StateOnly
}