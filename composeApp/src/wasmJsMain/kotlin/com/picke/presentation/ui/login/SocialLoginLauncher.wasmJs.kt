package com.picke.presentation.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.picke.config.AppConfig
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult

private const val KAKAO_AUTHORIZE_URL = "https://kauth.kakao.com/oauth/authorize"
private const val KAKAO_REDIRECT_PATH = "/oauth/kakao"
private const val GOOGLE_AUTHORIZE_URL = "https://accounts.google.com/o/oauth2/v2/auth"
private const val GOOGLE_REDIRECT_PATH = "/oauth/google"
private const val GOOGLE_SCOPE = "email profile"
private const val HOME_PATH = "/"
private const val STATE_STORAGE_KEY = "social_login_state"
private const val PARAMETER_CODE = "code"
private const val PARAMETER_STATE = "state"
private const val PARAMETER_ERROR = "error"
private const val ERROR_ACCESS_DENIED = "access_denied"
private const val PROMPT_LOGIN = "login"
private const val PROMPT_SELECT_ACCOUNT = "select_account"
private const val ACCESS_TYPE_OFFLINE = "offline"
private const val KAKAOTALK_USER_AGENT = "KAKAOTALK"
private const val KAKAOTALK_OPEN_EXTERNAL_URL = "kakaotalk://web/openExternal?url="

private fun userAgent(): String = js("window.navigator.userAgent")

private fun locationHref(): String = js("window.location.href")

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

private fun addPageRestoreListener(onRestore: () -> Unit): JsAny =
    js("(() => { const listener = (event) => { if (event.persisted) onRestore(); }; window.addEventListener('pageshow', listener); return listener; })()")

private fun removePageRestoreListener(listener: JsAny): Unit =
    js("window.removeEventListener('pageshow', listener)")

private class BrowserSocialLoginLauncher(
    private val onResult: (SocialLoginResult) -> Unit
) : SocialLoginLauncher {

    override fun launch(provider: Provider) {
        if (provider == Provider.GOOGLE && isKakaoTalkInAppBrowser()) {
            val externalBrowserUrl =
                KAKAOTALK_OPEN_EXTERNAL_URL + encodeUriComponent(locationHref())
            return navigateTo(externalBrowserUrl)
        }

        val clientId = clientId(provider)
        if (clientId.isEmpty()) return onResult(SocialLoginResult.Failure(provider))

        val state = createRandomState()
        saveSessionValue(STATE_STORAGE_KEY, state)
        navigateTo(authorizeUrl(provider, clientId, state))
    }

    fun consumeRedirectResult(): SocialLoginResult? {
        val provider = when (locationPathname()) {
            KAKAO_REDIRECT_PATH -> Provider.KAKAO
            GOOGLE_REDIRECT_PATH -> Provider.GOOGLE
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

            authCode.isEmpty() || state.isEmpty() || state != savedState -> {
                SocialLoginResult.Failure(provider)
            }

            else -> {
                SocialLoginResult.Success(
                    provider = provider,
                    authCode = authCode,
                    redirectUri = redirectUri(provider)
                )
            }
        }
    }

    private fun isKakaoTalkInAppBrowser(): Boolean =
        userAgent().contains(KAKAOTALK_USER_AGENT, ignoreCase = true)

    private fun clientId(provider: Provider): String = when (provider) {
        Provider.KAKAO -> AppConfig.KAKAO_REST_API_KEY
        Provider.GOOGLE -> AppConfig.GOOGLE_WEB_CLIENT_ID
    }

    private fun authorizeUrl(provider: Provider, clientId: String, state: String): String {
        val query = "response_type=code" +
            "&client_id=${encodeUriComponent(clientId)}" +
            "&redirect_uri=${encodeUriComponent(redirectUri(provider))}" +
            "&state=$state"
        return when (provider) {
            Provider.KAKAO -> "$KAKAO_AUTHORIZE_URL?$query&prompt=$PROMPT_LOGIN"

            Provider.GOOGLE -> {
                "$GOOGLE_AUTHORIZE_URL?$query" +
                    "&scope=${encodeUriComponent(GOOGLE_SCOPE)}" +
                    "&prompt=$PROMPT_SELECT_ACCOUNT" +
                    "&access_type=$ACCESS_TYPE_OFFLINE"
            }
        }
    }

    private fun redirectUri(provider: Provider): String = when (provider) {
        Provider.KAKAO -> locationOrigin() + KAKAO_REDIRECT_PATH
        Provider.GOOGLE -> locationOrigin() + GOOGLE_REDIRECT_PATH
    }
}

@Composable
actual fun rememberSocialLoginLauncher(onResult: (SocialLoginResult) -> Unit): SocialLoginLauncher {
    val launcher = remember { BrowserSocialLoginLauncher { result -> onResult(result) } }

    val currentOnResult by rememberUpdatedState(onResult)

    LaunchedEffect(launcher) {
        launcher.consumeRedirectResult()?.let { result -> currentOnResult(result) }
    }

    DisposableEffect(Unit) {
        val listener = addPageRestoreListener { currentOnResult(SocialLoginResult.Cancelled) }
        onDispose { removePageRestoreListener(listener) }
    }

    return launcher
}