package com.picke.presentation.ui.my.ticket

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.my.ticket.component.TicketBottomAction
import com.picke.presentation.ui.my.ticket.component.TicketCard
import com.picke.presentation.ui.my.ticket.component.TicketSkeleton
import com.picke.presentation.ui.my.ticket.model.TicketUiAction
import com.picke.presentation.ui.my.ticket.model.TicketUiEvent
import com.picke.presentation.ui.my.ticket.model.TicketUiModel
import com.picke.presentation.ui.my.ticket.model.TicketUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ticket_add_register
import com.picke.resources.ticket_check_in_my_page
import com.picke.resources.ticket_in_use
import com.picke.resources.ticket_info_period_range
import com.picke.resources.ticket_title
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TicketScreen(
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onReplaceWithRegister: () -> Unit,
    onNavigateBackAfterLoadFailed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TicketViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                TicketUiEvent.NavigateBack -> onNavigateBack()

                TicketUiEvent.NavigateToRegister -> onNavigateToRegister()

                TicketUiEvent.ReplaceWithRegister -> onReplaceWithRegister()

                TicketUiEvent.NavigateBackAfterLoadFailed -> onNavigateBackAfterLoadFailed()

                TicketUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    TicketContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun TicketContent(
    uiState: TicketUiState,
    onAction: (TicketUiAction) -> Unit,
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
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.ticket_title)),
            onBackClick = { onAction(TicketUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s40)
        ) {
            if (uiState.isLoading) {
                TicketSkeleton()
            } else {
                TicketInUseSection(tickets = uiState.tickets)

                TicketBottomAction(
                    caption = stringResource(Res.string.ticket_check_in_my_page),
                    buttonText = stringResource(Res.string.ticket_add_register),
                    onClick = { onAction(TicketUiAction.AddRegisterClick) }
                )
            }
        }
    }
}

@Composable
private fun TicketInUseSection(
    tickets: List<TicketUiModel>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Text(
            text = stringResource(Res.string.ticket_in_use),
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodyMdSemiBold
        )

        tickets.forEach { ticket ->
            TicketCard(
                maxMemberCount = ticket.maxMemberCount,
                period = stringResource(
                    Res.string.ticket_info_period_range,
                    ticket.startDateText,
                    ticket.endDateText
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketContentPreview() {
    PickeTheme {
        TicketContent(
            uiState = TicketUiState(
                isLoading = false,
                tickets = listOf(DummyData.dummyTicket)
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketContentLoadingPreview() {
    PickeTheme {
        TicketContent(
            uiState = TicketUiState(),
            onAction = {}
        )
    }
}