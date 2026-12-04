package com.picke.presentation.ui.my.point.model

sealed interface PointUiAction {

    sealed interface SideEffectOnly : PointUiAction

    data object BackClick : SideEffectOnly

    data object Refresh : PointUiAction
}