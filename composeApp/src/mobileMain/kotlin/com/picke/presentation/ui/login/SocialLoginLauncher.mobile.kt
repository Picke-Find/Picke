package com.picke.presentation.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult

private class UnsupportedSocialLoginLauncher(
    private val onResult: (SocialLoginResult) -> Unit
) : SocialLoginLauncher {

    override fun launch(provider: Provider) {
        onResult(SocialLoginResult.Failure(provider))
    }
}

@Composable
actual fun rememberSocialLoginLauncher(onResult: (SocialLoginResult) -> Unit): SocialLoginLauncher {
    val currentOnResult by rememberUpdatedState(onResult)

    return remember { UnsupportedSocialLoginLauncher { result -> currentOnResult(result) } }
}