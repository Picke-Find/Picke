package com.picke.presentation.ui.classroom.classdetail.model

sealed interface ClassDetailUiAction {

    sealed interface StateOnly : ClassDetailUiAction

    sealed interface SideEffectOnly : ClassDetailUiAction

    data object BackClick : SideEffectOnly
}