package com.picke.presentation.ui.my.ticket.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.my.ticket.model.TicketUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_nav_classroom
import com.picke.resources.ticket_description
import com.picke.resources.ticket_info_class_creation
import com.picke.resources.ticket_info_class_creation_value
import com.picke.resources.ticket_info_member
import com.picke.resources.ticket_info_member_value
import com.picke.resources.ticket_info_period
import com.picke.resources.ticket_info_period_range
import com.picke.resources.ticket_name
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TicketCard(
    ticket: TicketUiModel,
    modifier: Modifier = Modifier
) {
    val textColor = PickeTheme.colors.textDefault

    val period = stringResource(
        Res.string.ticket_info_period_range,
        ticket.startDateText,
        ticket.endDateText
    )

    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.cardBaseBorderDefault,
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PickeTheme.colors.surfaceBeigeStrong)
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_nav_classroom),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconLg),
                    tint = textColor
                )
                Text(
                    text = stringResource(Res.string.ticket_name, ticket.maxMemberCount),
                    color = textColor,
                    style = PickeTheme.typography.bodyLgBold
                )
            }

            Text(
                text = stringResource(Res.string.ticket_description),
                color = PickeTheme.colors.textPrimary,
                style = PickeTheme.typography.bodyXxsRegular
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PickeTheme.colors.cardBaseBackgroundDefault)
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
        ) {
            TicketInfoRow(
                label = stringResource(Res.string.ticket_info_member),
                value = stringResource(Res.string.ticket_info_member_value, ticket.maxMemberCount)
            )
            TicketInfoRow(
                label = stringResource(Res.string.ticket_info_period),
                value = period
            )
            TicketInfoRow(
                label = stringResource(Res.string.ticket_info_class_creation),
                value = stringResource(Res.string.ticket_info_class_creation_value)
            )
        }
    }
}

@Composable
private fun TicketInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.bodyXxsRegular
        )
        Text(
            text = value,
            color = PickeTheme.colors.textBody,
            style = PickeTheme.typography.bodyXxsSemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketCardPreview() {
    PickeTheme {
        TicketCard(ticket = DummyData.dummyTicket)
    }
}