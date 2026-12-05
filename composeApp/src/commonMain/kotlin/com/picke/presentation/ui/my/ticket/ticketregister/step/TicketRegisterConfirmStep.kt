package com.picke.presentation.ui.my.ticket.ticketregister.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.my.ticket.component.TicketBottomAction
import com.picke.presentation.ui.my.ticket.component.TicketCard
import com.picke.presentation.ui.my.ticket.component.TicketHeadline
import com.picke.presentation.ui.my.ticket.ticketregister.component.TicketRegisterNoticeCard
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketPreviewUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ticket_check_in_my_page
import com.picke.resources.ticket_info_period_from_registration
import com.picke.resources.ticket_register_action
import com.picke.resources.ticket_register_confirm_description
import com.picke.resources.ticket_register_confirm_headline
import com.picke.resources.ticket_register_notice
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TicketRegisterConfirmStep(
    ticket: TicketPreviewUiModel,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s40)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)) {
            TicketHeadline(
                title = stringResource(Res.string.ticket_register_confirm_headline),
                description = stringResource(Res.string.ticket_register_confirm_description),
                spacing = SpacingTokens.s8
            )

            TicketCard(
                maxMemberCount = ticket.maxMemberCount,
                period = stringResource(
                    Res.string.ticket_info_period_from_registration,
                    ticket.usageLabel
                )
            )

            TicketRegisterNoticeCard(message = stringResource(Res.string.ticket_register_notice))
        }

        TicketBottomAction(
            caption = stringResource(Res.string.ticket_check_in_my_page),
            buttonText = stringResource(Res.string.ticket_register_action),
            onClick = onRegisterClick
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketRegisterConfirmStepPreview() {
    PickeTheme {
        TicketRegisterConfirmStep(
            ticket = DummyData.dummyTicketPreview,
            onRegisterClick = {}
        )
    }
}