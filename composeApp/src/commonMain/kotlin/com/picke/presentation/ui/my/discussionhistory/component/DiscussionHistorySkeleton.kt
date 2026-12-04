package com.picke.presentation.ui.my.discussionhistory.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object DiscussionHistorySkeletonDimens {
    val badgeWidth = 40.dp
    val titleWidth = 160.dp
    val titleHeight = 20.dp
    val summaryLongWidth = 280.dp
    val summaryShortWidth = 200.dp
    val summaryHeight = 18.dp
    val dateWidth = 64.dp
    val dateHeight = 17.dp
}

private const val SKELETON_ITEM_COUNT = 4

@Composable
fun DiscussionHistorySkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        repeat(SKELETON_ITEM_COUNT) {
            DiscussionHistorySkeletonItem()
        }
    }
}

@Composable
private fun DiscussionHistorySkeletonItem(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PickeSkeletonLine(
                width = DiscussionHistorySkeletonDimens.badgeWidth,
                height = DiscussionHistorySkeletonDimens.titleHeight
            )
            PickeSkeletonLine(
                width = DiscussionHistorySkeletonDimens.titleWidth,
                height = DiscussionHistorySkeletonDimens.titleHeight
            )
        }

        Column(
            modifier = Modifier.padding(vertical = SpacingTokens.s6),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
        ) {
            PickeSkeletonLine(
                width = DiscussionHistorySkeletonDimens.summaryLongWidth,
                height = DiscussionHistorySkeletonDimens.summaryHeight
            )
            PickeSkeletonLine(
                width = DiscussionHistorySkeletonDimens.summaryShortWidth,
                height = DiscussionHistorySkeletonDimens.summaryHeight
            )
        }

        PickeSkeletonLine(
            width = DiscussionHistorySkeletonDimens.dateWidth,
            height = DiscussionHistorySkeletonDimens.dateHeight
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DiscussionHistorySkeletonPreview() {
    PickeTheme {
        DiscussionHistorySkeleton()
    }
}