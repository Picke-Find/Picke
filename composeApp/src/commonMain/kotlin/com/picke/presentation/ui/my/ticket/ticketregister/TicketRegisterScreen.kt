package com.picke.presentation.ui.my.ticket.ticketregister

import androidx.compose.foundation.background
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
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialog
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialogStyle
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterDialog
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterStep
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterUiAction
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterUiEvent
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterUiState
import com.picke.presentation.ui.my.ticket.ticketregister.step.TicketRegisterCodeStep
import com.picke.presentation.ui.my.ticket.ticketregister.step.TicketRegisterConfirmStep
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.dialog_dismiss
import com.picke.resources.ticket_register_dialog_active
import com.picke.resources.ticket_register_dialog_already_registered
import com.picke.resources.ticket_register_dialog_confirm
import com.picke.resources.ticket_register_dialog_expired
import com.picke.resources.ticket_register_dialog_invalid_code
import com.picke.resources.ticket_register_dialog_locked
import com.picke.resources.ticket_register_dialog_register
import com.picke.resources.ticket_register_dialog_register_failed
import com.picke.resources.ticket_register_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TicketRegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToTicket: () -> Unit,
    onNavigateToRegisterComplete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TicketRegisterViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navigationEventState,
        onBackCompleted = { viewModel.onAction(TicketRegisterUiAction.BackClick) }
    )

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                TicketRegisterUiEvent.NavigateBack -> onNavigateBack()

                TicketRegisterUiEvent.NavigateToTicket -> onNavigateToTicket()

                TicketRegisterUiEvent.NavigateToRegisterComplete -> onNavigateToRegisterComplete()
            }
        }
    }

    TicketRegisterContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun TicketRegisterContent(
    uiState: TicketRegisterUiState,
    onAction: (TicketRegisterUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.ticket_register_title)),
            onBackClick = { onAction(TicketRegisterUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20)
        ) {
            when (uiState.step) {
                TicketRegisterStep.CODE -> {
                    TicketRegisterCodeStep(
                        code = uiState.code,
                        isCodeCheckEnabled = uiState.isCodeCheckEnabled,
                        onCodeChange = { onAction(TicketRegisterUiAction.CodeChange(it)) },
                        onCodeCheckClick = { onAction(TicketRegisterUiAction.CodeCheckClick) }
                    )
                }

                TicketRegisterStep.CONFIRM -> {
                    uiState.ticket?.let { ticket ->
                        TicketRegisterConfirmStep(
                            ticket = ticket,
                            onRegisterClick = { onAction(TicketRegisterUiAction.RegisterClick) }
                        )
                    }
                }
            }
        }
    }

    uiState.dialog?.let { dialog ->
        when (dialog) {
            TicketRegisterDialog.ALREADY_REGISTERED -> {
                PickeConfirmDialog(
                    message = stringResource(dialog.messageRes()),
                    onConfirm = { onAction(TicketRegisterUiAction.DialogBackClick) },
                    onDismiss = { onAction(TicketRegisterUiAction.DialogDismiss) },
                    confirmText = stringResource(Res.string.dialog_dismiss),
                    dismissText = stringResource(Res.string.ticket_register_dialog_register),
                    style = PickeConfirmDialogStyle.BODY
                )
            }

            TicketRegisterDialog.INVALID_CODE,
            TicketRegisterDialog.REGISTER_FAILED,
            TicketRegisterDialog.EXPIRED,
            TicketRegisterDialog.LOCKED,
            TicketRegisterDialog.ACTIVE -> {
                PickeSingleActionDialog(
                    message = stringResource(dialog.messageRes()),
                    buttonText = stringResource(Res.string.ticket_register_dialog_confirm),
                    onConfirm = { onAction(TicketRegisterUiAction.DialogDismiss) },
                    onDismiss = { onAction(TicketRegisterUiAction.DialogDismiss) },
                    style = PickeSingleActionDialogStyle.BODY
                )
            }
        }
    }
}

private fun TicketRegisterDialog.messageRes(): StringResource = when (this) {
    TicketRegisterDialog.ALREADY_REGISTERED -> Res.string.ticket_register_dialog_already_registered
    TicketRegisterDialog.INVALID_CODE -> Res.string.ticket_register_dialog_invalid_code
    TicketRegisterDialog.REGISTER_FAILED -> Res.string.ticket_register_dialog_register_failed
    TicketRegisterDialog.EXPIRED -> Res.string.ticket_register_dialog_expired
    TicketRegisterDialog.LOCKED -> Res.string.ticket_register_dialog_locked
    TicketRegisterDialog.ACTIVE -> Res.string.ticket_register_dialog_active
}

@Preview(name = "코드 입력", showBackground = true)
@Composable
private fun TicketRegisterContentCodePreview() {
    PickeTheme {
        TicketRegisterContent(
            uiState = TicketRegisterUiState(code = "PICKE-30-DEMO"),
            onAction = {}
        )
    }
}

@Preview(name = "등록 확인", showBackground = true)
@Composable
private fun TicketRegisterContentConfirmPreview() {
    PickeTheme {
        TicketRegisterContent(
            uiState = TicketRegisterUiState(
                step = TicketRegisterStep.CONFIRM,
                ticket = DummyData.dummyTicketPreview
            ),
            onAction = {}
        )
    }
}

@Preview(name = "이미 등록된 이용권", showBackground = true, showSystemUi = true)
@Composable
private fun TicketRegisterContentAlreadyRegisteredPreview() {
    PickeTheme {
        TicketRegisterContent(
            uiState = TicketRegisterUiState(
                code = "PICKE-30-DEMO",
                dialog = TicketRegisterDialog.ALREADY_REGISTERED
            ),
            onAction = {}
        )
    }
}

@Preview(name = "코드 오류", showBackground = true, showSystemUi = true)
@Composable
private fun TicketRegisterContentInvalidCodePreview() {
    PickeTheme {
        TicketRegisterContent(
            uiState = TicketRegisterUiState(
                code = "PICKE-30-DEMO",
                dialog = TicketRegisterDialog.INVALID_CODE
            ),
            onAction = {}
        )
    }
}