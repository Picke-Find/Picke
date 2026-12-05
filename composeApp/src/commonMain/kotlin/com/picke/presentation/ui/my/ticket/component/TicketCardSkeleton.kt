package com.picke.presentation.ui.my.ticket.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object TicketCardSkeletonDimens {
    val cardHeight = 193.dp
}

@Composable
fun TicketCardSkeleton(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(TicketCardSkeletonDimens.cardHeight)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .shimmer()
    )
}

@Preview(showBackground = true)
@Composable
private fun TicketCardSkeletonPreview() {
    PickeTheme {
        TicketCardSkeleton(modifier = Modifier.padding(SpacingTokens.s16))
    }
}