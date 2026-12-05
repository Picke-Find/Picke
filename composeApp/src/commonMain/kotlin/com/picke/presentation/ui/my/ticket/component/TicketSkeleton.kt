package com.picke.presentation.ui.my.ticket.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object TicketSkeletonDimens {
    val sectionTitleWidth = 100.dp
    val sectionTitleHeight = 22.dp
    val cardHeight = 193.dp
}

@Composable
fun TicketSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        PickeSkeletonLine(
            width = TicketSkeletonDimens.sectionTitleWidth,
            height = TicketSkeletonDimens.sectionTitleHeight
        )
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(TicketSkeletonDimens.cardHeight)
                .clip(RoundedCornerShape(RadiusTokens.default))
                .shimmer()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketSkeletonPreview() {
    PickeTheme {
        TicketSkeleton()
    }
}