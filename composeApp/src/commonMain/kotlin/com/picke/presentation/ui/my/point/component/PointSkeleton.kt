package com.picke.presentation.ui.my.point.component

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

private object PointSkeletonDimens {
    val titleWidth = 120.dp
    val titleHeight = 20.dp
    val dateWidth = 64.dp
    val dateHeight = 14.dp
    val amountWidth = 48.dp
    val amountHeight = 20.dp
    val changeWidth = 24.dp
    val changeHeight = 14.dp
}

private const val SKELETON_ITEM_COUNT = 8

@Composable
fun PointSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        repeat(SKELETON_ITEM_COUNT) {
            PointSkeletonItem()
        }
    }
}

@Composable
private fun PointSkeletonItem(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(SpacingTokens.s16),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)) {
            PickeSkeletonLine(
                width = PointSkeletonDimens.titleWidth,
                height = PointSkeletonDimens.titleHeight
            )
            PickeSkeletonLine(
                width = PointSkeletonDimens.dateWidth,
                height = PointSkeletonDimens.dateHeight
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            horizontalAlignment = Alignment.End
        ) {
            PickeSkeletonLine(
                width = PointSkeletonDimens.amountWidth,
                height = PointSkeletonDimens.amountHeight
            )
            PickeSkeletonLine(
                width = PointSkeletonDimens.changeWidth,
                height = PointSkeletonDimens.changeHeight
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PointSkeletonPreview() {
    PickeTheme {
        PointSkeleton()
    }
}