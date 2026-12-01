package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun PickeSortFilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = PickeTheme.colors.colorElementPrimary
    val backgroundColor =
        if (isSelected) primaryColor else PickeTheme.colors.colorElementPrimaryLighter
    val textColor =
        if (isSelected) PickeTheme.colors.colorTextInverse else PickeTheme.colors.colorTextPrimary

    val shape = RoundedCornerShape(RadiusTokens.default)
    val borderModifier = if (isSelected) {
        Modifier
    } else {
        Modifier.border(
            width = ComponentNumberTokens.borderWidthRegular,
            color = primaryColor,
            shape = shape
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .then(borderModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingTokens.s12, vertical = SpacingTokens.s6),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            style = PickeTheme.typography.bodyXsMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeSortFilterChipPreview() {
    PickeTheme {
        Row(
            modifier = Modifier.padding(SpacingTokens.s16),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            PickeSortFilterChip(text = "인기순", isSelected = true, onClick = {})
            PickeSortFilterChip(text = "최신순", isSelected = false, onClick = {})
        }
    }
}