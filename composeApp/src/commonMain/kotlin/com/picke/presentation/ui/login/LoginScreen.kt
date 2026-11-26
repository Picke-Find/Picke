package com.picke.presentation.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.login.component.TermsOfServiceBottomSheet
import com.picke.presentation.ui.login.model.LoginUiAction
import com.picke.presentation.ui.login.model.LoginUiEvent
import com.picke.presentation.ui.login.model.LoginUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.SocialBrandColors
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.app_name
import com.picke.resources.login_google_failed
import com.picke.resources.login_kakao_failed
import com.picke.resources.login_retry
import com.picke.resources.login_with_google
import com.picke.resources.login_with_kakao
import com.picke.resources.login_your_think
import com.picke.resources.logo_login_google
import com.picke.resources.logo_login_kakao
import com.picke.resources.logo_picke
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object LoginScreenDimens {
    val logoWidth = 240.dp
    val logoHeight = 100.dp
    val logoBottomSpace = 72.dp
}

@Composable
fun LoginScreen(
    onNavigateToMain: (isNewUser: Boolean) -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    val socialLoginLauncher = rememberSocialLoginLauncher(
        onResult = { result -> viewModel.onAction(LoginUiAction.SocialLoginResultReceive(result)) }
    )

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is LoginUiEvent.NavigateToMain -> {
                    onNavigateToMain(event.isNewUser)
                }

                is LoginUiEvent.LaunchSocialLogin -> {
                    socialLoginLauncher.launch(event.provider)
                }

                LoginUiEvent.ShowKakaoLoginFailedToast -> {
                    toastState.show(getString(Res.string.login_kakao_failed))
                }

                LoginUiEvent.ShowGoogleLoginFailedToast -> {
                    toastState.show(getString(Res.string.login_google_failed))
                }

                LoginUiEvent.ShowLoginFailedToast -> {
                    toastState.show(getString(Res.string.login_retry))
                }
            }
        }
    }

    LoginContent(
        uiState = uiState,
        onAction = viewModel::onAction
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onAction: (LoginUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PickeTheme.colors.backgroundSubtle),
        contentAlignment = Alignment.Center
    ) {
        LoginLogoSection()

        LoginButtonSection(
            isRequesting = uiState.isRequesting,
            onKakaoClick = { onAction(LoginUiAction.KakaoLoginClick) },
            onGoogleClick = { onAction(LoginUiAction.GoogleLoginClick) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        uiState.isNewUser?.let {
            TermsOfServiceBottomSheet(onConfirm = { onAction(LoginUiAction.TermsAgreeClick) })
        }
    }
}

@Composable
private fun LoginLogoSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.login_your_think),
            color = PickeTheme.colors.gray200,
            style = PickeTheme.typography.headingSm
        )
        Image(
            painter = painterResource(Res.drawable.logo_picke),
            contentDescription = stringResource(Res.string.app_name),
            modifier = Modifier.size(
                width = LoginScreenDimens.logoWidth,
                height = LoginScreenDimens.logoHeight
            )
        )
        Spacer(modifier = Modifier.height(LoginScreenDimens.logoBottomSpace))
    }
}

@Composable
private fun LoginButtonSection(
    isRequesting: Boolean,
    onKakaoClick: () -> Unit,
    onGoogleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = SpacingTokens.s24)
            .padding(bottom = SpacingTokens.s32),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isRequesting) {
            CircularProgressIndicator(color = PickeTheme.colors.primary900)
            Spacer(modifier = Modifier.height(SpacingTokens.s16))
        } else {
            PickeButton(
                text = stringResource(Res.string.login_with_kakao),
                onClick = onKakaoClick,
                backgroundColor = SocialBrandColors.kakaoYellow,
                textColor = PickeTheme.colors.textDefault,
                iconRes = Res.drawable.logo_login_kakao
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s16))
            PickeButton(
                text = stringResource(Res.string.login_with_google),
                onClick = onGoogleClick,
                backgroundColor = SocialBrandColors.googleWhite,
                textColor = PickeTheme.colors.textDefault,
                iconRes = Res.drawable.logo_login_google
            )
        }
    }
}

@Preview(name = "Login - 기본")
@Composable
private fun LoginScreenPreview() {
    PickeTheme {
        LoginContent(
            uiState = LoginUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "Login - 로딩중")
@Composable
private fun LoginScreenLoadingPreview() {
    PickeTheme {
        LoginContent(
            uiState = LoginUiState(isRequesting = true),
            onAction = {}
        )
    }
}