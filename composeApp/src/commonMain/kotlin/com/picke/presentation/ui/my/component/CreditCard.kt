package com.picke.presentation.ui.my.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeBadgeColor
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.my_charge_free
import com.picke.resources.my_point
import com.picke.resources.my_point_symbol
import org.jetbrains.compose.resources.stringResource

private object CreditCardDimens {
    val pointSymbolSize = 24.dp
}

@Composable
fun CreditCard(
    credit: Int,
    onClick: () -> Unit,
    onChargeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusTokens.default))
            .background(PickeTheme.colors.primary800)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(CreditCardDimens.pointSymbolSize)
                    .background(color = PickeTheme.colors.secondary300, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.my_point_symbol),
                    color = PickeTheme.colors.colorTextBasic,
                    style = PickeTheme.typography.captionMdBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                Text(
                    text = stringResource(Res.string.my_point),
                    color = PickeTheme.colors.textInverse,
                    style = PickeTheme.typography.bodyXxsSemiBold
                )
                Text(
                    text = credit.toString(),
                    color = PickeTheme.colors.textSecondary,
                    style = PickeTheme.typography.bodyXxsSemiBold
                )
            }
        }

        PickeBadge(
            text = stringResource(Res.string.my_charge_free),
            modifier = Modifier
                .clip(RoundedCornerShape(RadiusTokens.default))
                .clickable(onClick = onChargeClick),
            color = PickeBadgeColor.SECONDARY_SOLID,
            horizontalPadding = SpacingTokens.s8
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CreditCardPreview() {
    PickeTheme {
        CreditCard(
            credit = 240,
            onClick = {},
            onChargeClick = {}
        )
    }
}