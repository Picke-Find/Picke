package com.picke.presentation.ui.login.model

sealed interface LoginUiEvent {

    data class NavigateToMain(val isNewUser: Boolean) : LoginUiEvent

    data class LaunchSocialLogin(val provider: Provider) : LoginUiEvent

    data object ShowKakaoLoginFailedToast : LoginUiEvent

    data object ShowGoogleLoginFailedToast : LoginUiEvent

    data object ShowLoginFailedToast : LoginUiEvent
}