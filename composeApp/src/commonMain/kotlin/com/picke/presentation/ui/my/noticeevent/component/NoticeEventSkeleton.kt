package com.picke.presentation.ui.my.noticeevent.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object NoticeEventSkeletonDimens {
    val badgeWidth = 44.dp
    val badgeHeight = 18.dp
    val titleWidth = 200.dp
    val titleHeight = 20.dp
    val dateWidth = 64.dp
    val dateHeight = 14.dp
}

private const val SKELETON_ITEM_COUNT = 6

@Composable
fun NoticeEventSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        repeat(SKELETON_ITEM_COUNT) {
            NoticeEventSkeletonItem()
        }
    }
}

@Composable
private fun NoticeEventSkeletonItem(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.cardBaseBackgroundDefault, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.cardBaseBorderDefault,
                shape = shape
            )
            .padding(SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        PickeSkeletonLine(
            width = NoticeEventSkeletonDimens.badgeWidth,
            height = NoticeEventSkeletonDimens.badgeHeight
        )
        PickeSkeletonLine(
            width = NoticeEventSkeletonDimens.titleWidth,
            height = NoticeEventSkeletonDimens.titleHeight
        )
        PickeSkeletonLine(
            width = NoticeEventSkeletonDimens.dateWidth,
            height = NoticeEventSkeletonDimens.dateHeight
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoticeEventSkeletonPreview() {
    PickeTheme {
        NoticeEventSkeleton()
    }
}