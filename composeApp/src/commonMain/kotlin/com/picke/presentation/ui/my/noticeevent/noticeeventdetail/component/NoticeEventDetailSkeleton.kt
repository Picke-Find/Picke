package com.picke.presentation.ui.my.noticeevent.noticeeventdetail.component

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

private object NoticeEventDetailSkeletonDimens {
    val titleWidth = 200.dp
    val titleHeight = 20.dp
    val dateWidth = 64.dp
    val dateHeight = 14.dp
    val bodyWidth = 280.dp
    val bodyHeight = 160.dp
}

@Composable
fun NoticeEventDetailSkeleton(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = shape
            )
            .padding(SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        PickeSkeletonLine(
            width = NoticeEventDetailSkeletonDimens.titleWidth,
            height = NoticeEventDetailSkeletonDimens.titleHeight
        )
        PickeSkeletonLine(
            width = NoticeEventDetailSkeletonDimens.dateWidth,
            height = NoticeEventDetailSkeletonDimens.dateHeight
        )
        PickeSkeletonLine(
            width = NoticeEventDetailSkeletonDimens.bodyWidth,
            height = NoticeEventDetailSkeletonDimens.bodyHeight
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoticeEventDetailSkeletonPreview() {
    PickeTheme {
        NoticeEventDetailSkeleton()
    }
}