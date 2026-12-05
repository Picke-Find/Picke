package com.picke.presentation.ui.my.ticket.ticketregistercomplete

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.my.ticket.component.TicketBottomAction
import com.picke.presentation.ui.my.ticket.component.TicketCard
import com.picke.presentation.ui.my.ticket.component.TicketCardSkeleton
import com.picke.presentation.ui.my.ticket.component.TicketHeadline
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.model.TicketRegisterCompleteUiAction
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.model.TicketRegisterCompleteUiEvent
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.model.TicketRegisterCompleteUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ticket_check_in_my_page
import com.picke.resources.ticket_info_period_range
import com.picke.resources.ticket_register_complete_check
import com.picke.resources.ticket_register_complete_description
import com.picke.resources.ticket_register_complete_headline
import com.picke.resources.ticket_register_title
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TicketRegisterCompleteScreen(
    onNavigateBack: () -> Unit,
    onNavigateToTicket: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TicketRegisterCompleteViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                TicketRegisterCompleteUiEvent.NavigateBack -> onNavigateBack()

                TicketRegisterCompleteUiEvent.NavigateToTicket -> onNavigateToTicket()

                TicketRegisterCompleteUiEvent.ShowLoadFailedToast -> {
                    toastState.show(getString(Res.string.toast_load_failed))
                }
            }
        }
    }

    TicketRegisterCompleteContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun TicketRegisterCompleteContent(
    uiState: TicketRegisterCompleteUiState,
    onAction: (TicketRegisterCompleteUiAction) -> Unit,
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
            onBackClick = { onAction(TicketRegisterCompleteUiAction.BackClick) },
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
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)) {
                TicketHeadline(
                    title = stringResource(Res.string.ticket_register_complete_headline),
                    description = stringResource(Res.string.ticket_register_complete_description),
                    isCentered = true
                )

                when {
                    uiState.isLoading -> TicketCardSkeleton()

                    uiState.ticket != null -> {
                        TicketCard(
                            maxMemberCount = uiState.ticket.maxMemberCount,
                            period = stringResource(
                                Res.string.ticket_info_period_range,
                                uiState.ticket.startDateText,
                                uiState.ticket.endDateText
                            )
                        )
                    }

                    else -> PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
                }
            }

            TicketBottomAction(
                caption = stringResource(Res.string.ticket_check_in_my_page),
                buttonText = stringResource(Res.string.ticket_register_complete_check),
                onClick = { onAction(TicketRegisterCompleteUiAction.TicketCheckClick) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketRegisterCompleteContentPreview() {
    PickeTheme {
        TicketRegisterCompleteContent(
            uiState = TicketRegisterCompleteUiState(
                isLoading = false,
                ticket = DummyData.dummyTicket
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun TicketRegisterCompleteContentLoadingPreview() {
    PickeTheme {
        TicketRegisterCompleteContent(
            uiState = TicketRegisterCompleteUiState(),
            onAction = {}
        )
    }
}