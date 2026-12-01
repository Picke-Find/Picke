package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveUiAction {

    sealed interface SideEffectOnly : PerspectiveUiAction

    data object BackClick : SideEffectOnly

    data object Refresh : PerspectiveUiAction

    data object ListEndReach : PerspectiveUiAction
}