package com.picke.presentation.ui.my.setting.withdraw.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object WithdrawSkeletonDimens {
    val titleWidth = 260.dp
    val titleHeight = 23.dp
    val descriptionWidth = 300.dp
    val descriptionHeight = 16.dp
    val checkboxSize = 24.dp
    val reasonWidth = 160.dp
    val reasonHeight = 16.dp
}

private const val SKELETON_DESCRIPTION_LINE_COUNT = 2
private const val SKELETON_REASON_COUNT = 5

@Composable
fun WithdrawSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        PickeSkeletonLine(
            width = WithdrawSkeletonDimens.titleWidth,
            height = WithdrawSkeletonDimens.titleHeight,
            modifier = Modifier.padding(
                start = SpacingTokens.s20,
                top = SpacingTokens.s40,
                end = SpacingTokens.s20,
                bottom = SpacingTokens.s20
            )
        )

        Column(
            modifier = Modifier.padding(horizontal = SpacingTokens.s20),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
        ) {
            repeat(SKELETON_DESCRIPTION_LINE_COUNT) {
                PickeSkeletonLine(
                    width = WithdrawSkeletonDimens.descriptionWidth,
                    height = WithdrawSkeletonDimens.descriptionHeight
                )
            }
        }

        Column(
            modifier = Modifier.padding(
                start = SpacingTokens.s20,
                top = SpacingTokens.s16,
                end = SpacingTokens.s20
            ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
        ) {
            repeat(SKELETON_REASON_COUNT) {
                WithdrawReasonItemSkeleton()
            }
        }
    }
}

@Composable
private fun WithdrawReasonItemSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            modifier = Modifier
                .size(WithdrawSkeletonDimens.checkboxSize)
                .clip(CircleShape)
                .shimmer()
        )

        PickeSkeletonLine(
            width = WithdrawSkeletonDimens.reasonWidth,
            height = WithdrawSkeletonDimens.reasonHeight
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WithdrawSkeletonPreview() {
    PickeTheme {
        WithdrawSkeleton()
    }
}