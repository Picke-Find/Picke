package com.picke.presentation.ui.perspective.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private const val SKELETON_CARD_COUNT = 4

private object PerspectiveSkeletonDimens {
    val statsOptionWidth = 70.dp
    val statsTitleWidth = 40.dp
    val statsTitleHeight = 14.dp
    val statsRatioWidth = 32.dp
    val statsRatioHeight = 16.dp
    val badgeWidth = 96.dp
    val badgeHeight = 20.dp
    val ratioBarAreaHeight = 35.dp
    val ratioBarHeight = 6.dp
    val tabMinHeight = 44.dp
    val tabTitleWidth = 64.dp
    val tabTitleHeight = 20.dp
    val nicknameWidth = 72.dp
    val nicknameHeight = 16.dp
    val timeWidth = 40.dp
    val timeHeight = 12.dp
    val optionBadgeWidth = 64.dp
    val contentFirstLineWidth = 260.dp
    val contentSecondLineWidth = 200.dp
    val contentLineHeight = 16.dp
    val countWidth = 40.dp
    val countHeight = 16.dp
}

@Composable
fun PerspectiveSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        PerspectiveStatsSkeleton()
        PerspectiveTabBarSkeleton()
        PerspectiveListSkeleton()
    }
}

@Composable
fun PerspectiveListSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        repeat(SKELETON_CARD_COUNT) {
            PerspectiveItemCardSkeleton()
        }
    }
}

@Composable
private fun PerspectiveStatsSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s4),
        verticalAlignment = Alignment.Bottom
    ) {
        PerspectiveStatsOptionSkeleton()

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = SpacingTokens.s8),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PickeSkeletonLine(
                width = PerspectiveSkeletonDimens.badgeWidth,
                height = PerspectiveSkeletonDimens.badgeHeight
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PerspectiveSkeletonDimens.ratioBarAreaHeight)
                    .padding(horizontal = SpacingTokens.s8),
                contentAlignment = Alignment.Center
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(PerspectiveSkeletonDimens.ratioBarHeight)
                        .clip(CircleShape)
                        .shimmer()
                )
            }
        }

        PerspectiveStatsOptionSkeleton()
    }
}

@Composable
private fun PerspectiveStatsOptionSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(PerspectiveSkeletonDimens.statsOptionWidth),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(
            modifier = Modifier
                .size(ComponentNumberTokens.avatarMd)
                .clip(CircleShape)
                .shimmer()
        )
        PickeSkeletonLine(
            width = PerspectiveSkeletonDimens.statsTitleWidth,
            height = PerspectiveSkeletonDimens.statsTitleHeight
        )
        PickeSkeletonLine(
            width = PerspectiveSkeletonDimens.statsRatioWidth,
            height = PerspectiveSkeletonDimens.statsRatioHeight
        )
    }
}

@Composable
private fun PerspectiveTabBarSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PerspectiveSkeletonDimens.tabMinHeight),
            contentAlignment = Alignment.Center
        ) {
            PickeSkeletonLine(
                width = PerspectiveSkeletonDimens.tabTitleWidth,
                height = PerspectiveSkeletonDimens.tabTitleHeight
            )
        }
        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderGray
        )
    }
}

@Composable
private fun PerspectiveItemCardSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(
                horizontal = SpacingTokens.s16,
                vertical = SpacingTokens.s12
            ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(
                    modifier = Modifier
                        .size(ComponentNumberTokens.avatarSm)
                        .clip(CircleShape)
                        .shimmer()
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(SpacingTokens.s2)
                ) {
                    PickeSkeletonLine(
                        width = PerspectiveSkeletonDimens.nicknameWidth,
                        height = PerspectiveSkeletonDimens.nicknameHeight
                    )
                    PickeSkeletonLine(
                        width = PerspectiveSkeletonDimens.timeWidth,
                        height = PerspectiveSkeletonDimens.timeHeight
                    )
                }

                PickeSkeletonLine(
                    width = PerspectiveSkeletonDimens.optionBadgeWidth,
                    height = PerspectiveSkeletonDimens.badgeHeight
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                PickeSkeletonLine(
                    width = PerspectiveSkeletonDimens.contentFirstLineWidth,
                    height = PerspectiveSkeletonDimens.contentLineHeight
                )
                PickeSkeletonLine(
                    width = PerspectiveSkeletonDimens.contentSecondLineWidth,
                    height = PerspectiveSkeletonDimens.contentLineHeight
                )
            }

            PickeSkeletonLine(
                width = PerspectiveSkeletonDimens.countWidth,
                height = PerspectiveSkeletonDimens.countHeight
            )
        }

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorDividerBeige
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PerspectiveSkeletonPreview() {
    PickeTheme {
        PerspectiveSkeleton()
    }
}