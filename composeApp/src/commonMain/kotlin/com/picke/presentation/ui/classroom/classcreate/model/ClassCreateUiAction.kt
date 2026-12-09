package com.picke.presentation.ui.classroom.classcreate.model

sealed interface ClassCreateUiAction {

    sealed interface StateOnly : ClassCreateUiAction

    sealed interface SideEffectOnly : ClassCreateUiAction

    data object BackClick : SideEffectOnly

    data class MethodSelect(val method: ClassCreateMethod) : StateOnly

    data class GuideClick(val method: ClassCreateMethod) : StateOnly

    data object GuideSheetDismiss : StateOnly
}