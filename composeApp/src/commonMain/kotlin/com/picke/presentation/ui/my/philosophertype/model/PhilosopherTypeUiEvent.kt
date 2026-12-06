package com.picke.presentation.ui.my.philosophertype.model

sealed interface PhilosopherTypeUiEvent {

    data object NavigateBack : PhilosopherTypeUiEvent

    data object ShowLoadFailedToast : PhilosopherTypeUiEvent

    data object ShowActionFailedToast : PhilosopherTypeUiEvent

    data object ShowLinkCopiedToast : PhilosopherTypeUiEvent
}