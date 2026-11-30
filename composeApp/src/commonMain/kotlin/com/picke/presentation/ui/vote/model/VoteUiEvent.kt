package com.picke.presentation.ui.vote.model

sealed interface VoteUiEvent {

    data object NavigateBack : VoteUiEvent

    data class NavigateToNextStep(val battleId: Long) : VoteUiEvent

    data object ShowLoadFailedToast : VoteUiEvent

    data object ShowActionFailedToast : VoteUiEvent

    data object ShowLinkCopiedToast : VoteUiEvent
}