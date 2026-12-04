package com.picke.presentation.ui.my.setting.withdraw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.my.setting.component.SettingLoadingOverlay
import com.picke.presentation.ui.my.setting.withdraw.component.WithdrawReasonItem
import com.picke.presentation.ui.my.setting.withdraw.component.WithdrawSkeleton
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiAction
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiEvent
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiState
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawalReason
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.setting_withdraw_confirm
import com.picke.resources.setting_withdraw_confirm_message
import com.picke.resources.setting_withdraw_description
import com.picke.resources.setting_withdraw_dismiss
import com.picke.resources.setting_withdraw_go_back
import com.picke.resources.setting_withdraw_reason_battle_style
import com.picke.resources.setting_withdraw_reason_inconvenient
import com.picke.resources.setting_withdraw_reason_no_time
import com.picke.resources.setting_withdraw_reason_no_topic
import com.picke.resources.setting_withdraw_reason_rarely_use
import com.picke.resources.setting_withdraw_reason_required
import com.picke.resources.setting_withdraw_submit
import com.picke.resources.setting_withdraw_title
import com.picke.resources.setting_withdraw_title_with_nickname
import com.picke.resources.toast_action_failed
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WithdrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WithdrawViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                WithdrawUiEvent.NavigateBack -> onNavigateBack()

                WithdrawUiEvent.NavigateToLogin -> onNavigateToLogin()

                WithdrawUiEvent.ShowReasonRequiredToast -> toastState.show(getString(Res.string.setting_withdraw_reason_required))

                WithdrawUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    WithdrawContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun WithdrawContent(
    uiState: WithdrawUiState,
    onAction: (WithdrawUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PickeTheme.colors.backgroundBeige)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (uiState.isLoading) {
                WithdrawSkeleton(modifier = Modifier.weight(1f))
            } else {
                WithdrawReasonSection(
                    nickname = uiState.nickname,
                    selectedReason = uiState.selectedReason,
                    onReasonSelect = { reason -> onAction(WithdrawUiAction.ReasonSelect(reason)) },
                    modifier = Modifier.weight(1f)
                )
            }

            WithdrawBottomSection(
                onSubmitClick = { onAction(WithdrawUiAction.SubmitClick) },
                onReturnClick = { onAction(WithdrawUiAction.ReturnClick) }
            )
        }

        if (uiState.isRequesting) {
            SettingLoadingOverlay()
        }
    }

    if (uiState.isConfirmDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.setting_withdraw_confirm_message),
            onConfirm = { onAction(WithdrawUiAction.WithdrawConfirm) },
            onDismiss = { onAction(WithdrawUiAction.WithdrawDismiss) },
            confirmText = stringResource(Res.string.setting_withdraw_confirm),
            dismissText = stringResource(Res.string.setting_withdraw_dismiss),
            style = PickeConfirmDialogStyle.BODY
        )
    }
}

@Composable
private fun WithdrawReasonSection(
    nickname: String?,
    selectedReason: WithdrawalReason?,
    onReasonSelect: (WithdrawalReason) -> Unit,
    modifier: Modifier = Modifier
) {
    val title = if (nickname != null) {
        stringResource(Res.string.setting_withdraw_title_with_nickname, nickname)
    } else {
        stringResource(Res.string.setting_withdraw_title)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(
                start = SpacingTokens.s20,
                top = SpacingTokens.s40,
                end = SpacingTokens.s20,
                bottom = SpacingTokens.s20
            ),
            color = PickeTheme.colors.colorTextPrimary,
            style = PickeTheme.typography.headingMd
        )
        Text(
            text = stringResource(Res.string.setting_withdraw_description),
            modifier = Modifier.padding(horizontal = SpacingTokens.s20),
            color = PickeTheme.colors.colorTextBody,
            style = PickeTheme.typography.bodySmMedium
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)) {
            WithdrawalReason.entries.forEach { reason ->
                WithdrawReasonItem(
                    text = stringResource(reason.labelRes()),
                    isSelected = reason == selectedReason,
                    onClick = { onReasonSelect(reason) }
                )
            }
        }
    }
}

@Composable
private fun WithdrawBottomSection(
    onSubmitClick: () -> Unit,
    onReturnClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        PickeButton(
            text = stringResource(Res.string.setting_withdraw_submit),
            onClick = onSubmitClick,
            modifier = Modifier.weight(1f),
            backgroundColor = PickeTheme.colors.colorButtonSecondaryFill,
            textColor = PickeTheme.colors.colorTextPrimary
        )
        PickeButton(
            text = stringResource(Res.string.setting_withdraw_go_back),
            onClick = onReturnClick,
            modifier = Modifier.weight(1f),
            textColor = PickeTheme.colors.colorTextInverse
        )
    }
}

private fun WithdrawalReason.labelRes(): StringResource = when (this) {
    WithdrawalReason.NOT_USED_OFTEN -> Res.string.setting_withdraw_reason_rarely_use
    WithdrawalReason.NO_INTERESTING_BATTLES -> Res.string.setting_withdraw_reason_no_topic
    WithdrawalReason.BATTLE_STYLE_NOT_FIT -> Res.string.setting_withdraw_reason_battle_style
    WithdrawalReason.SERVICE_INCONVENIENT -> Res.string.setting_withdraw_reason_inconvenient
    WithdrawalReason.NO_TIME -> Res.string.setting_withdraw_reason_no_time
}

@Preview(showBackground = true)
@Composable
private fun WithdrawContentPreview() {
    PickeTheme {
        WithdrawContent(
            uiState = WithdrawUiState(
                isLoading = false,
                nickname = DummyData.dummyMyPage.profile.nickname,
                selectedReason = WithdrawalReason.BATTLE_STYLE_NOT_FIT
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WithdrawContentLoadingPreview() {
    PickeTheme {
        WithdrawContent(
            uiState = WithdrawUiState(),
            onAction = {}
        )
    }
}