package com.picke.presentation.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.picke.presentation.ui.component.PickeButtonIconAlignment
import com.picke.presentation.ui.login.component.TermsOfServiceBottomSheet
import com.picke.presentation.ui.login.model.LoginUiAction
import com.picke.presentation.ui.login.model.LoginUiEvent
import com.picke.presentation.ui.login.model.LoginUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.SocialBrandColors
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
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
    val logoWidth = 135.dp
    val logoHeight = 90.dp
    val buttonSectionMinHeight = 120.dp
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PickeTheme.colors.backgroundSubtle)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LoginLogoSection(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        LoginButtonSection(
            isProgressVisible = uiState.isProgressVisible,
            onKakaoClick = { onAction(LoginUiAction.KakaoLoginClick) },
            onGoogleClick = { onAction(LoginUiAction.GoogleLoginClick) },
            modifier = Modifier.padding(bottom = SpacingTokens.s40)
        )
    }

    uiState.isNewUser?.let {
        TermsOfServiceBottomSheet(onConfirm = { onAction(LoginUiAction.TermsAgreeClick) })
    }
}

@Composable
private fun LoginLogoSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.login_your_think),
            color = PickeTheme.colors.gray200,
            style = PickeTheme.typography.bodyLgSemiBold
        )
        Image(
            painter = painterResource(Res.drawable.logo_picke),
            contentDescription = stringResource(Res.string.app_name),
            modifier = Modifier.size(
                width = LoginScreenDimens.logoWidth,
                height = LoginScreenDimens.logoHeight
            )
        )
    }
}

@Composable
private fun LoginButtonSection(
    isProgressVisible: Boolean,
    onKakaoClick: () -> Unit,
    onGoogleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = LoginScreenDimens.buttonSectionMinHeight)
            .padding(horizontal = SpacingTokens.s16),
        contentAlignment = Alignment.Center
    ) {
        if (isProgressVisible) {
            CircularProgressIndicator(color = PickeTheme.colors.primary900)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)) {
                PickeButton(
                    text = stringResource(Res.string.login_with_kakao),
                    onClick = onKakaoClick,
                    backgroundColor = SocialBrandColors.kakaoYellow,
                    textColor = PickeTheme.colors.textDefault,
                    iconRes = Res.drawable.logo_login_kakao,
                    iconAlignment = PickeButtonIconAlignment.START,
                    minHeight = ComponentNumberTokens.buttonPrimaryLargeHeight
                )
                PickeButton(
                    text = stringResource(Res.string.login_with_google),
                    onClick = onGoogleClick,
                    backgroundColor = PickeTheme.colors.beige50,
                    textColor = PickeTheme.colors.textDefault,
                    iconRes = Res.drawable.logo_login_google,
                    iconAlignment = PickeButtonIconAlignment.START,
                    minHeight = ComponentNumberTokens.buttonPrimaryLargeHeight
                )
            }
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