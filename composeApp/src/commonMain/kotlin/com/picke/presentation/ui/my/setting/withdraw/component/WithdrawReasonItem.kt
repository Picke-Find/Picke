package com.picke.presentation.ui.my.setting.withdraw.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_check
import org.jetbrains.compose.resources.painterResource

private object WithdrawReasonItemDimens {
    val checkboxSize = 24.dp
}

@Composable
fun WithdrawReasonItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor =
        if (isSelected) PickeTheme.colors.colorTextBasic else PickeTheme.colors.colorTextMuted

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = SpacingTokens.s20),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WithdrawReasonCheckbox(isSelected = isSelected)

        Text(
            text = text,
            color = textColor,
            style = PickeTheme.typography.bodySmMedium
        )
    }
}

@Composable
private fun WithdrawReasonCheckbox(
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor =
        if (isSelected) PickeTheme.colors.colorBorderPrimary else PickeTheme.colors.colorElementPrimaryLighter
    val borderColor =
        if (isSelected) PickeTheme.colors.colorBorderPrimary else PickeTheme.colors.colorElementPrimaryLight

    Box(
        modifier = modifier
            .size(WithdrawReasonItemDimens.checkboxSize)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = borderColor,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(ComponentNumberTokens.iconXs),
                tint = PickeTheme.colors.colorIconInverse
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WithdrawReasonItemPreview() {
    PickeTheme {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)) {
            WithdrawReasonItem(
                text = "자주 이용하지 않아요",
                isSelected = false,
                onClick = {}
            )
            WithdrawReasonItem(
                text = "배틀 방식이 제게 잘 맞지 않아요",
                isSelected = true,
                onClick = {}
            )
        }
    }
}