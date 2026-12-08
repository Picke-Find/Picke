package com.picke.presentation.ui.classroom.classdetail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object ClassDetailSkeletonDimens {
    val badgeWidth = 44.dp
    val badgeHeight = 20.dp
    val titleWidth = 220.dp
    val titleHeight = 28.dp
    val infoHeight = 124.dp
    val battleHeight = 129.dp
}

@Composable
fun ClassDetailSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)) {
            PickeSkeletonLine(
                width = ClassDetailSkeletonDimens.badgeWidth,
                height = ClassDetailSkeletonDimens.badgeHeight
            )
            PickeSkeletonLine(
                width = ClassDetailSkeletonDimens.titleWidth,
                height = ClassDetailSkeletonDimens.titleHeight
            )
        }

        ClassDetailSkeletonBlock(height = ClassDetailSkeletonDimens.infoHeight)
        ClassDetailSkeletonBlock(height = ClassDetailSkeletonDimens.battleHeight)

        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)) {
            ClassDetailSkeletonBlock(height = ComponentNumberTokens.buttonPrimaryLargeHeight)
            ClassDetailSkeletonBlock(height = ComponentNumberTokens.buttonPrimaryLargeHeight)
        }
    }
}

@Composable
private fun ClassDetailSkeletonBlock(
    height: Dp,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .shimmer()
    )
}

@Preview(showBackground = true)
@Composable
private fun ClassDetailSkeletonPreview() {
    PickeTheme {
        ClassDetailSkeleton()
    }
}