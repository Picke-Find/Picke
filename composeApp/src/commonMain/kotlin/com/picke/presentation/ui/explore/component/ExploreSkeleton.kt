package com.picke.presentation.ui.explore.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object ExploreSkeletonDimens {
    val thumbnailWidth = 76.dp
    val thumbnailHeight = 105.dp
    val tagWidth = 48.dp
    val tagHeight = 20.dp
    val titleWidth = 200.dp
    val titleHeight = 18.dp
    val summaryWidth = 240.dp
    val summaryHeight = 14.dp
    val infoWidth = 96.dp
    val infoHeight = 16.dp
}

private const val SKELETON_ITEM_COUNT = 6

@Composable
fun ExploreSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        repeat(SKELETON_ITEM_COUNT) {
            ExploreSkeletonItem()
        }
    }
}

@Composable
private fun ExploreSkeletonItem(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            PickeSkeletonLine(
                width = ExploreSkeletonDimens.thumbnailWidth,
                height = ExploreSkeletonDimens.thumbnailHeight
            )

            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                PickeSkeletonLine(
                    width = ExploreSkeletonDimens.tagWidth,
                    height = ExploreSkeletonDimens.tagHeight
                )
                PickeSkeletonLine(
                    width = ExploreSkeletonDimens.titleWidth,
                    height = ExploreSkeletonDimens.titleHeight
                )
                PickeSkeletonLine(
                    width = ExploreSkeletonDimens.summaryWidth,
                    height = ExploreSkeletonDimens.summaryHeight
                )
                PickeSkeletonLine(
                    width = ExploreSkeletonDimens.infoWidth,
                    height = ExploreSkeletonDimens.infoHeight
                )
            }
        }

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeige
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreSkeletonPreview() {
    PickeTheme {
        ExploreSkeleton()
    }
}