package com.picke.presentation.ui.login.model

sealed interface LoginUiAction {

    data object KakaoLoginClick : LoginUiAction

    data object GoogleLoginClick : LoginUiAction

    data class SocialLoginResultReceive(val result: SocialLoginResult) : LoginUiAction
}