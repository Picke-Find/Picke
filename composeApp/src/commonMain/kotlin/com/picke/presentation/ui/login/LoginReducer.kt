package com.picke.presentation.ui.login

import com.picke.presentation.ui.login.model.LoginMutation
import com.picke.presentation.ui.login.model.LoginUiAction
import com.picke.presentation.ui.login.model.LoginUiState
import com.picke.presentation.ui.login.model.SocialLoginResult

internal fun reduce(state: LoginUiState, action: LoginUiAction): LoginUiState = when (action) {
    LoginUiAction.KakaoLoginClick -> {
        if (state.isRequesting) state else state.copy(isRequesting = true)
    }

    LoginUiAction.GoogleLoginClick -> {
        if (state.isRequesting) state else state.copy(isRequesting = true)
    }

    LoginUiAction.TermsAgreeClick -> {
        state.copy(isNewUser = null)
    }

    is LoginUiAction.SocialLoginResultReceive -> {
        if (action.result is SocialLoginResult.Success) state.copy(isRequesting = true) else state
    }
}

internal fun reduce(state: LoginUiState, mutation: LoginMutation): LoginUiState {
    val reduced = when (mutation) {
        LoginMutation.RequestFailed -> state

        LoginMutation.AutoLoginFailed -> state.copy(isLoading = false)

        LoginMutation.SocialLoginCancelled -> state

        is LoginMutation.TermsAgreementRequired -> {
            state.copy(isLoading = false, isNewUser = mutation.isNewUser)
        }
    }
    return if (mutation is LoginMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}