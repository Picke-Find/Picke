package com.picke.presentation.ui.my.ticket.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object TicketSkeletonDimens {
    val sectionTitleWidth = 100.dp
    val sectionTitleHeight = 22.dp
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

        TicketCardSkeleton()
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketSkeletonPreview() {
    PickeTheme {
        TicketSkeleton()
    }
}