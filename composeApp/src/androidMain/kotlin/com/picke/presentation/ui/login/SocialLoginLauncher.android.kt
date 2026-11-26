package com.picke.presentation.ui.login

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.kakao.sdk.auth.AuthCodeClient
import com.kakao.sdk.auth.model.Prompt
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.picke.config.AppConfig
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult

private class AndroidSocialLoginLauncher(
    private val context: Context,
    private val onResult: (SocialLoginResult) -> Unit
) : SocialLoginLauncher {

    override fun launch(provider: Provider) {
        when (provider) {
            Provider.KAKAO -> loginWithKakao()
            Provider.GOOGLE -> onResult(SocialLoginResult.Failure(provider))
        }
    }

    private fun loginWithKakao() {
        if (AppConfig.KAKAO_DEBUG_APPKEY.isEmpty()) {
            onResult(SocialLoginResult.Failure(Provider.KAKAO))
            return
        }

        if (AuthCodeClient.instance.isKakaoTalkLoginAvailable(context)) {
            AuthCodeClient.instance.authorizeWithKakaoTalk(context) { authCode, error ->
                when {
                    error.isCancelled() -> onResult(SocialLoginResult.Cancelled)
                    error != null -> loginWithKakaoAccount()
                    else -> onResult(kakaoResult(authCode))
                }
            }
        } else {
            loginWithKakaoAccount()
        }
    }

    private fun loginWithKakaoAccount() {
        AuthCodeClient.instance.authorizeWithKakaoAccount(
            context = context,
            prompts = listOf(Prompt.LOGIN)
        ) { authCode, error ->
            when {
                error.isCancelled() -> onResult(SocialLoginResult.Cancelled)
                error != null -> onResult(SocialLoginResult.Failure(Provider.KAKAO))
                else -> onResult(kakaoResult(authCode))
            }
        }
    }

    private fun kakaoResult(authCode: String?): SocialLoginResult = if (authCode.isNullOrEmpty()) {
        SocialLoginResult.Failure(Provider.KAKAO)
    } else {
        SocialLoginResult.Success(
            provider = Provider.KAKAO,
            authCode = authCode,
            redirectUri = "kakao${AppConfig.KAKAO_DEBUG_APPKEY}://oauth"
        )
    }

    private fun Throwable?.isCancelled(): Boolean =
        this is ClientError && reason == ClientErrorCause.Cancelled
}

@Composable
actual fun rememberSocialLoginLauncher(onResult: (SocialLoginResult) -> Unit): SocialLoginLauncher {
    val context = LocalContext.current

    val currentOnResult by rememberUpdatedState(onResult)

    return remember(context) {
        AndroidSocialLoginLauncher(context) { result ->
            currentOnResult(result)
        }
    }
}