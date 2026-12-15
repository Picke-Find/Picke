package com.picke.presentation.model

sealed interface AppUiAction {

    sealed interface SideEffectOnly : AppUiAction

    data class MainEnter(val isNewUser: Boolean) : SideEffectOnly

    data object NotificationPermissionAgreeClick : AppUiAction

    data object NotificationPermissionSheetDismiss : AppUiAction
}