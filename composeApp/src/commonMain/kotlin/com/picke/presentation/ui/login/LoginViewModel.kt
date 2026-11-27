package com.picke.presentation.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.local.LocalPreferencesUseCases
import com.picke.domain.feature.auth.usecase.LoginUseCase
import com.picke.domain.feature.auth.usecase.RefreshAccessTokenUseCase
import com.picke.presentation.ui.login.model.LoginMutation
import com.picke.presentation.ui.login.model.LoginUiAction
import com.picke.presentation.ui.login.model.LoginUiEvent
import com.picke.presentation.ui.login.model.LoginUiState
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val refreshAccessTokenUseCase: RefreshAccessTokenUseCase,
    private val preferencesUseCases: LocalPreferencesUseCases
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(LoginUiState(isLoading = preferencesUseCases.checkRefreshToken()))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<LoginUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<LoginUiEvent> = _uiEvent.receiveAsFlow()

    init {
        checkAutoLogin()
    }

    fun onAction(action: LoginUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: LoginUiState, action: LoginUiAction) {
        when (action) {
            LoginUiAction.KakaoLoginClick -> {
                if (!state.isRequesting) sendEvent(LoginUiEvent.LaunchSocialLogin(Provider.KAKAO))
            }

            LoginUiAction.GoogleLoginClick -> {
                if (!state.isRequesting) sendEvent(LoginUiEvent.LaunchSocialLogin(Provider.GOOGLE))
            }

            LoginUiAction.TermsAgreeClick -> {
                state.isNewUser?.let { isNewUser -> agreeTerms(isNewUser) }
            }

            is LoginUiAction.SocialLoginResultReceive -> {
                handleSocialLoginResult(action.result)
            }
        }
    }

    private fun sendEvent(event: LoginUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun checkAutoLogin() {
        if (!_uiState.value.isLoading) return

        viewModelScope.launch {
            refreshAccessTokenUseCase()
                .onSuccess {
                    if (preferencesUseCases.checkTermsAgreed()) {
                        sendEvent(LoginUiEvent.NavigateToMain(isNewUser = false))
                    } else {
                        _uiState.update {
                            reduce(it, LoginMutation.TermsAgreementRequired(isNewUser = false))
                        }
                    }
                }
                .onFailure {
                    preferencesUseCases.clearAll()
                    _uiState.update { reduce(it, LoginMutation.AutoLoginFailed) }
                }
        }
    }

    private fun agreeTerms(isNewUser: Boolean) {
        preferencesUseCases.saveTermsAgreed()
        sendEvent(LoginUiEvent.NavigateToMain(isNewUser = isNewUser))
    }

    private fun handleSocialLoginResult(result: SocialLoginResult) {
        when (result) {
            is SocialLoginResult.Success -> {
                login(
                    provider = result.provider,
                    authCode = result.authCode,
                    redirectUri = result.redirectUri
                )
            }

            is SocialLoginResult.Failure -> {
                _uiState.update { reduce(it, LoginMutation.RequestFailed) }
                sendEvent(socialLoginFailedEvent(result.provider))
            }

            SocialLoginResult.Cancelled -> {
                _uiState.update { reduce(it, LoginMutation.SocialLoginCancelled) }
            }
        }
    }

    private fun login(provider: Provider, authCode: String, redirectUri: String) {
        viewModelScope.launch {
            loginUseCase(
                redirectUri = redirectUri,
                provider = provider.name,
                authCode = authCode
            ).onSuccess { authToken ->
                val needsTermsAgreement =
                    authToken.isNewUser || !preferencesUseCases.checkTermsAgreed()
                preferencesUseCases.saveUserTag(authToken.userTag)
                preferencesUseCases.saveLoginProvider(provider.name)
                if (needsTermsAgreement) {
                    _uiState.update {
                        reduce(
                            it,
                            LoginMutation.TermsAgreementRequired(isNewUser = authToken.isNewUser)
                        )
                    }
                } else {
                    sendEvent(LoginUiEvent.NavigateToMain(isNewUser = authToken.isNewUser))
                }
            }.onFailure {
                _uiState.update { reduce(it, LoginMutation.RequestFailed) }
                sendEvent(LoginUiEvent.ShowLoginFailedToast)
            }
        }
    }

    private fun socialLoginFailedEvent(provider: Provider): LoginUiEvent = when (provider) {
        Provider.KAKAO -> LoginUiEvent.ShowKakaoLoginFailedToast
        Provider.GOOGLE -> LoginUiEvent.ShowGoogleLoginFailedToast
    }
}