package com.picke.presentation.ui.vote.model

sealed interface VoteUiEvent {

    data object NavigateBack : VoteUiEvent

    data class NavigateToPostVote(val battleId: Long) : VoteUiEvent

    data object NavigateToTabScreen : VoteUiEvent

    data object ShowLoadFailedToast : VoteUiEvent

    data object ShowActionFailedToast : VoteUiEvent
}