package com.picke.presentation.ui.login.model

sealed interface SocialLoginResult {

    data class Success(
        val provider: Provider,
        val authCode: String,
        val redirectUri: String
    ) : SocialLoginResult

    data class Failure(val provider: Provider) : SocialLoginResult

    data object Cancelled : SocialLoginResult
}