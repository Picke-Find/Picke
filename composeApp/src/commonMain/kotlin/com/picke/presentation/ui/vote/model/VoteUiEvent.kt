package com.picke.presentation.ui.vote.model

sealed interface VoteUiEvent {

    data object NavigateBack : VoteUiEvent

    data object ShowLoadFailedToast : VoteUiEvent
}