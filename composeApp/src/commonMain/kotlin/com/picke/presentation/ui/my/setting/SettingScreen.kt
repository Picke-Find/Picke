package com.picke.presentation.ui.my.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.my.component.MyPageMenuItem
import com.picke.presentation.ui.my.setting.component.SettingLoadingOverlay
import com.picke.presentation.ui.my.setting.model.SettingUiAction
import com.picke.presentation.ui.my.setting.model.SettingUiEvent
import com.picke.presentation.ui.my.setting.model.SettingUiState
import com.picke.presentation.ui.my.setting.policy.PolicyViewerHost
import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.my_setting
import com.picke.resources.my_setting_alarm
import com.picke.resources.setting_logout_dialog_confirm
import com.picke.resources.setting_logout_dialog_dismiss
import com.picke.resources.setting_logout_dialog_message
import com.picke.resources.setting_menu_logout
import com.picke.resources.setting_menu_privacy
import com.picke.resources.setting_menu_terms
import com.picke.resources.setting_menu_withdraw
import com.picke.resources.toast_action_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettingAlarm: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    PolicyViewerHost { openPolicy ->
        LaunchedEffect(Unit) {
            viewModel.uiEvent.collect { event ->
                when (event) {
                    SettingUiEvent.NavigateBack -> onNavigateBack()

                    SettingUiEvent.NavigateToSettingAlarm -> onNavigateToSettingAlarm()

                    SettingUiEvent.NavigateToWithdraw -> onNavigateToWithdraw()

                    SettingUiEvent.NavigateToLogin -> onNavigateToLogin()

                    is SettingUiEvent.OpenPolicy -> openPolicy(event.document)

                    SettingUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
                }
            }
        }

        SettingContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            modifier = modifier
        )
    }
}

@Composable
private fun SettingContent(
    uiState: SettingUiState,
    onAction: (SettingUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                title = PickeTopAppBarTitle.Center(stringResource(Res.string.my_setting)),
                onBackClick = { onAction(SettingUiAction.BackClick) },
                titleColor = PickeTheme.colors.textSubtler
            )

            SettingMenuSection(
                onAction = onAction,
                modifier = Modifier.weight(1f)
            )
        }

        if (uiState.isRequesting) {
            SettingLoadingOverlay()
        }
    }

    if (uiState.isLogoutDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.setting_logout_dialog_message),
            onConfirm = { onAction(SettingUiAction.LogoutConfirm) },
            onDismiss = { onAction(SettingUiAction.LogoutDismiss) },
            confirmText = stringResource(Res.string.setting_logout_dialog_confirm),
            dismissText = stringResource(Res.string.setting_logout_dialog_dismiss),
            style = PickeConfirmDialogStyle.BODY
        )
    }
}

@Composable
private fun SettingMenuSection(
    onAction: (SettingUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(top = SpacingTokens.s12)
    ) {
        if (isSettingAlarmMenuVisible()) {
            MyPageMenuItem(
                title = stringResource(Res.string.my_setting_alarm),
                onClick = { onAction(SettingUiAction.AlarmSettingClick) }
            )
        }
        MyPageMenuItem(
            title = stringResource(Res.string.setting_menu_privacy),
            onClick = { onAction(SettingUiAction.PolicyClick(PolicyDocument.PRIVACY_POLICY)) }
        )
        MyPageMenuItem(
            title = stringResource(Res.string.setting_menu_terms),
            onClick = { onAction(SettingUiAction.PolicyClick(PolicyDocument.TERMS_OF_SERVICE)) }
        )
        MyPageMenuItem(
            title = stringResource(Res.string.setting_menu_withdraw),
            onClick = { onAction(SettingUiAction.WithdrawClick) }
        )
        MyPageMenuItem(
            title = stringResource(Res.string.setting_menu_logout),
            onClick = { onAction(SettingUiAction.LogoutClick) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingContentPreview() {
    PickeTheme {
        SettingContent(
            uiState = SettingUiState(),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingContentRequestingPreview() {
    PickeTheme {
        SettingContent(
            uiState = SettingUiState(isRequesting = true),
            onAction = {}
        )
    }
}