package com.picke.presentation.ui.classroom.classresult.component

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
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object ClassResultSkeletonDimens {
    val tagWidth = 56.dp
    val lineHeight = 14.dp
    val titleWidth = 240.dp
    val titleHeight = 24.dp
    val deadlineWidth = 140.dp
    val tabHeight = 44.dp
    val participationHeight = 140.dp
    val stanceHeight = 220.dp
    val insightHeight = 160.dp
}

@Composable
fun ClassResultSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            PickeSkeletonLine(
                width = ClassResultSkeletonDimens.tagWidth,
                height = ClassResultSkeletonDimens.lineHeight
            )
            PickeSkeletonLine(
                width = ClassResultSkeletonDimens.titleWidth,
                height = ClassResultSkeletonDimens.titleHeight
            )
            PickeSkeletonLine(
                width = ClassResultSkeletonDimens.deadlineWidth,
                height = ClassResultSkeletonDimens.lineHeight
            )
        }

        ClassResultSkeletonBlock(height = ClassResultSkeletonDimens.tabHeight)
        ClassResultSkeletonBlock(height = ClassResultSkeletonDimens.participationHeight)
        ClassResultSkeletonBlock(height = ClassResultSkeletonDimens.stanceHeight)
        ClassResultSkeletonBlock(height = ClassResultSkeletonDimens.insightHeight)
    }
}

@Composable
private fun ClassResultSkeletonBlock(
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
private fun ClassResultSkeletonPreview() {
    PickeTheme {
        ClassResultSkeleton()
    }
}