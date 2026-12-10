package com.picke.presentation.ui.classroom.classresult.model

sealed interface ClassResultUiAction {

    sealed interface SideEffectOnly : ClassResultUiAction

    data object BackClick : SideEffectOnly

    data object InsightRetryClick : ClassResultUiAction
}