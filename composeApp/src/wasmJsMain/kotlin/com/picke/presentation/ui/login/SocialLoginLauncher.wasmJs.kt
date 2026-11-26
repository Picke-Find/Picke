@file:OptIn(ExperimentalWasmJsInterop::class)

package com.picke.presentation.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.picke.config.AppConfig
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult

private const val KAKAO_AUTHORIZE_URL = "https://kauth.kakao.com/oauth/authorize"
private const val KAKAO_REDIRECT_PATH = "/oauth/kakao"
private const val HOME_PATH = "/"
private const val STATE_STORAGE_KEY = "social_login_state"
private const val PARAMETER_CODE = "code"
private const val PARAMETER_STATE = "state"
private const val PARAMETER_ERROR = "error"
private const val ERROR_ACCESS_DENIED = "access_denied"
private const val PROMPT_LOGIN = "login"

private fun locationOrigin(): String = js("window.location.origin")

private fun locationPathname(): String = js("window.location.pathname")

private fun queryParameter(name: String): String =
    js("new URLSearchParams(window.location.search).get(name) || ''")

private fun navigateTo(url: String): Unit = js("window.location.assign(url)")

private fun replacePath(path: String): Unit = js("window.history.replaceState(null, '', path)")

private fun encodeUriComponent(value: String): String = js("encodeURIComponent(value)")

private fun createRandomState(): String =
    js("Array.from(crypto.getRandomValues(new Uint8Array(16)), (byte) => byte.toString(16).padStart(2, '0')).join('')")

private fun saveSessionValue(key: String, value: String): Unit =
    js("window.sessionStorage.setItem(key, value)")

private fun readSessionValue(key: String): String = js("window.sessionStorage.getItem(key) || ''")

private fun removeSessionValue(key: String): Unit = js("window.sessionStorage.removeItem(key)")

private class BrowserSocialLoginLauncher(
    private val onResult: (SocialLoginResult) -> Unit
) : SocialLoginLauncher {

    override fun launch(provider: Provider) {
        val authorizeUrl = when (provider) {
            Provider.KAKAO -> KAKAO_AUTHORIZE_URL
            Provider.GOOGLE -> return onResult(SocialLoginResult.Failure(provider))
        }
        val clientId = AppConfig.KAKAO_REST_API_KEY
        if (clientId.isEmpty()) return onResult(SocialLoginResult.Failure(provider))

        val state = createRandomState()
        saveSessionValue(STATE_STORAGE_KEY, state)
        navigateTo(
            "$authorizeUrl?response_type=code" +
                "&client_id=${encodeUriComponent(clientId)}" +
                "&redirect_uri=${encodeUriComponent(redirectUri(provider))}" +
                "&state=$state" +
                "&prompt=$PROMPT_LOGIN"
        )
    }

    fun consumeRedirectResult(): SocialLoginResult? {
        val provider = when (locationPathname()) {
            KAKAO_REDIRECT_PATH -> Provider.KAKAO
            else -> return null
        }
        val authCode = queryParameter(PARAMETER_CODE)
        val state = queryParameter(PARAMETER_STATE)
        val error = queryParameter(PARAMETER_ERROR)
        val savedState = readSessionValue(STATE_STORAGE_KEY)
        removeSessionValue(STATE_STORAGE_KEY)
        replacePath(HOME_PATH)

        return when {
            error == ERROR_ACCESS_DENIED -> SocialLoginResult.Cancelled
            authCode.isEmpty() || state.isEmpty() || state != savedState ->
                SocialLoginResult.Failure(provider)

            else -> SocialLoginResult.Success(
                provider = provider,
                authCode = authCode,
                redirectUri = redirectUri(provider)
            )
        }
    }

    private fun redirectUri(provider: Provider): String = when (provider) {
        Provider.KAKAO -> locationOrigin() + KAKAO_REDIRECT_PATH
        Provider.GOOGLE -> locationOrigin()
    }
}

@Composable
actual fun rememberSocialLoginLauncher(onResult: (SocialLoginResult) -> Unit): SocialLoginLauncher {
    val launcher = remember { BrowserSocialLoginLauncher { result -> onResult(result) } }

    val currentOnResult by rememberUpdatedState(onResult)

    LaunchedEffect(launcher) {
        launcher.consumeRedirectResult()?.let { result -> currentOnResult(result) }
    }

    return launcher
}