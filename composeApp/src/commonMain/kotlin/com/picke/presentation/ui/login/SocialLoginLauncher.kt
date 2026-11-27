package com.picke.presentation.ui.login

import androidx.compose.runtime.Composable
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult

interface SocialLoginLauncher {

    fun launch(provider: Provider)
}

@Composable
expect fun rememberSocialLoginLauncher(onResult: (SocialLoginResult) -> Unit): SocialLoginLauncher