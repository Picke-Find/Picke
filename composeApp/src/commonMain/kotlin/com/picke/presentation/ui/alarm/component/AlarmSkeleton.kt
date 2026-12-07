package com.picke.presentation.ui.alarm.component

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

private object AlarmSkeletonDimens {
    val titleWidth = 120.dp
    val captionHeight = 16.dp
    val timeWidth = 40.dp
    val bodyWidth = 220.dp
    val bodyHeight = 20.dp
}

private const val SKELETON_ITEM_COUNT = 6

@Composable
fun AlarmSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        repeat(SKELETON_ITEM_COUNT) {
            AlarmSkeletonItem()
        }
    }
}

@Composable
private fun AlarmSkeletonItem(modifier: Modifier = Modifier) {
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
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s16),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PickeSkeletonLine(
            width = ComponentNumberTokens.iconLg,
            height = ComponentNumberTokens.iconLg
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PickeSkeletonLine(
                    width = AlarmSkeletonDimens.titleWidth,
                    height = AlarmSkeletonDimens.captionHeight
                )
                PickeSkeletonLine(
                    width = AlarmSkeletonDimens.timeWidth,
                    height = AlarmSkeletonDimens.captionHeight
                )
            }
            PickeSkeletonLine(
                width = AlarmSkeletonDimens.bodyWidth,
                height = AlarmSkeletonDimens.bodyHeight
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmSkeletonPreview() {
    PickeTheme {
        AlarmSkeleton()
    }
}