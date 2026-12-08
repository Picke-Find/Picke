package com.picke.presentation.ui.todaybattle.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.PickeVersusBadgeSize
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object TodayBattleSkeletonDimens {
    val imageHeight = 512.dp
    val representativeWidth = 40.dp
    val representativeHeight = 12.dp
    val titleWidth = 120.dp
    val titleHeight = 22.dp
    val stanceWidth = 160.dp
    val stanceHeight = 12.dp
}

@Composable
fun TodayBattleSkeleton(modifier: Modifier = Modifier) {
    val shimmerBaseColor = PickeTheme.colors.gray600
    val shimmerHighlightColor = PickeTheme.colors.gray400

    Box(modifier = modifier.fillMaxSize()) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(TodayBattleSkeletonDimens.imageHeight)
                .shimmer(baseColor = shimmerBaseColor, highlightColor = shimmerHighlightColor)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(
                    start = SpacingTokens.s16,
                    end = SpacingTokens.s16,
                    bottom = SpacingTokens.s40
                ),
            verticalArrangement = Arrangement.spacedBy(
                space = SpacingTokens.s32,
                alignment = Alignment.Bottom
            )
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)) {
                    TodayBattleOptionCardSkeleton(
                        shimmerBaseColor = shimmerBaseColor,
                        shimmerHighlightColor = shimmerHighlightColor
                    )
                    TodayBattleOptionCardSkeleton(
                        shimmerBaseColor = shimmerBaseColor,
                        shimmerHighlightColor = shimmerHighlightColor
                    )
                }

                Spacer(
                    modifier = Modifier
                        .size(PickeVersusBadgeSize.LARGE.size)
                        .clip(CircleShape)
                        .shimmer(
                            baseColor = shimmerBaseColor,
                            highlightColor = shimmerHighlightColor
                        )
                )
            }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ComponentNumberTokens.buttonPrimaryLargeHeight)
                    .clip(RoundedCornerShape(RadiusTokens.default))
                    .shimmer(baseColor = shimmerBaseColor, highlightColor = shimmerHighlightColor)
            )
        }
    }
}

@Composable
private fun TodayBattleOptionCardSkeleton(
    shimmerBaseColor: Color,
    shimmerHighlightColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = TodayBattleOptionCardDimens.minHeight)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .background(PickeTheme.colors.colorElementGrayDark)
            .padding(vertical = SpacingTokens.s24),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PickeSkeletonLine(
            width = TodayBattleSkeletonDimens.representativeWidth,
            height = TodayBattleSkeletonDimens.representativeHeight,
            baseColor = shimmerBaseColor,
            highlightColor = shimmerHighlightColor
        )
        Spacer(modifier = Modifier.height(SpacingTokens.s8))
        PickeSkeletonLine(
            width = TodayBattleSkeletonDimens.titleWidth,
            height = TodayBattleSkeletonDimens.titleHeight,
            baseColor = shimmerBaseColor,
            highlightColor = shimmerHighlightColor
        )
        Spacer(modifier = Modifier.height(TodayBattleOptionCardDimens.stanceTopSpacing))
        PickeSkeletonLine(
            width = TodayBattleSkeletonDimens.stanceWidth,
            height = TodayBattleSkeletonDimens.stanceHeight,
            baseColor = shimmerBaseColor,
            highlightColor = shimmerHighlightColor
        )
    }
}

@Preview
@Composable
private fun TodayBattleSkeletonPreview() {
    PickeTheme {
        TodayBattleSkeleton(modifier = Modifier.background(PickeTheme.colors.gray800))
    }
}