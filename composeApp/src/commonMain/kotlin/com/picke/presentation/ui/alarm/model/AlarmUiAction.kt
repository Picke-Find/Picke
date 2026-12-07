package com.picke.presentation.ui.alarm.model

sealed interface AlarmUiAction {

    sealed interface StateOnly : AlarmUiAction

    sealed interface SideEffectOnly : AlarmUiAction

    data object BackClick : SideEffectOnly

    data object ReadAllClick : AlarmUiAction

    data class CategorySelect(val category: AlarmCategory) : StateOnly

    data class AlarmClick(val item: AlarmUiModel) : SideEffectOnly
}