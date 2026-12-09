package com.picke.presentation.ui.classroom.classshare.component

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
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object ClassShareSkeletonDimens {
    val codeHeight = 244.dp
    val battleHeight = 180.dp
}

@Composable
fun ClassShareSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)
    ) {
        ClassShareSkeletonBlock(height = ClassShareSkeletonDimens.codeHeight)
        ClassShareSkeletonBlock(height = ClassShareSkeletonDimens.battleHeight)
    }
}

@Composable
private fun ClassShareSkeletonBlock(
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
private fun ClassShareSkeletonPreview() {
    PickeTheme {
        ClassShareSkeleton(modifier = Modifier.padding(SpacingTokens.s16))
    }
}