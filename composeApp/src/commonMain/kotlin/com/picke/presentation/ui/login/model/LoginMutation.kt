package com.picke.presentation.ui.login.model

internal sealed interface LoginMutation {

    sealed interface RequestFinished : LoginMutation

    data object RequestFailed : RequestFinished

    data object AutoLoginFailed : LoginMutation

    data object SocialLoginCancelled : RequestFinished

    data class TermsAgreementRequired(val isNewUser: Boolean) : RequestFinished
}