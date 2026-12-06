package com.picke.presentation.ui.my.battleproposal.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object BattleProposalCategoryChipDimens {
    val minHeight = 32.dp
}

@Composable
fun BattleProposalCategoryChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor =
        if (isSelected) PickeTheme.colors.colorButtonPrimaryFill else Color.Transparent
    val textColor =
        if (isSelected) PickeTheme.colors.colorTextInverse else PickeTheme.colors.colorTextMuted

    Box(
        modifier = modifier
            .heightIn(min = BattleProposalCategoryChipDimens.minHeight)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingTokens.s12),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            style = PickeTheme.typography.bodySmMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BattleProposalCategoryChipPreview() {
    PickeTheme {
        Row {
            BattleProposalCategoryChip(
                text = "철학",
                isSelected = true,
                onClick = {}
            )

            BattleProposalCategoryChip(
                text = "문학",
                isSelected = false,
                onClick = {}
            )
        }
    }
}