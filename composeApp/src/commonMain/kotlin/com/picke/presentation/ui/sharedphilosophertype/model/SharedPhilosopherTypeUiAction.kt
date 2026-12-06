package com.picke.presentation.ui.sharedphilosophertype.model

sealed interface SharedPhilosopherTypeUiAction {

    data object BackClick : SharedPhilosopherTypeUiAction

    data object MyPhilosopherTypeClick : SharedPhilosopherTypeUiAction
}