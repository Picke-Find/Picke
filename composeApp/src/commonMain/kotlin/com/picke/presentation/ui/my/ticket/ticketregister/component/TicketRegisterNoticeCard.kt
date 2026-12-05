package com.picke.presentation.ui.my.ticket.ticketregister.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_megaphone
import org.jetbrains.compose.resources.painterResource

@Composable
fun TicketRegisterNoticeCard(
    message: String,
    modifier: Modifier = Modifier
) {
    val contentColor = PickeTheme.colors.textPrimary

    val shape = RoundedCornerShape(RadiusTokens.default)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.surfacePrimarySubtle)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderPrimaryLight,
                shape = shape
            )
            .padding(SpacingTokens.s12),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_megaphone),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconLg),
            tint = contentColor
        )
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            color = contentColor,
            style = PickeTheme.typography.bodyXxsRegular
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketRegisterNoticeCardPreview() {
    PickeTheme {
        TicketRegisterNoticeCard(message = "등록하는 순간 이용 기간이 시작돼요\n클래스를 만들기 전에도 기간은 흘러가요")
    }
}