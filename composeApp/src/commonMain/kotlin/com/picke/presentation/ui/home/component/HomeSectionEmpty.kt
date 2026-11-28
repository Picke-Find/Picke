package com.picke.presentation.ui.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens

private object HomeSectionEmptyDimens {
    val width = 220.dp
    val height = 274.dp
}

@Composable
fun HomeSectionEmpty(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = HomeSectionEmptyDimens.width, height = HomeSectionEmptyDimens.height)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
            .background(PickeTheme.colors.surfaceBeigeSubtle),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = PickeTheme.colors.textMuted,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmRegular
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeSectionEmptyPreview() {
    PickeTheme {
        HomeSectionEmpty(message = "지금 뜨는 배틀이 아직 없어요")
    }
}