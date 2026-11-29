package com.picke.presentation.ui.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object HomeSkeletonDimens {
    val trendingTitleWidth = 120.dp
    val bestBattleTitleWidth = 80.dp
    val newBattleTitleWidth = 100.dp
    val bestCommentSectionTitleWidth = 80.dp
    val sectionTitleHeight = 20.dp
    val editorPickBadgeWidth = 70.dp
    val editorPickCounterWidth = 32.dp
    val editorPickTitleWidth = 160.dp
    val editorPickSummaryWidth = 240.dp
    val editorPickSummaryShortWidth = 200.dp
    val editorPickTagWidth = 100.dp
    val editorPickViewCountWidth = 40.dp
    val trendingCardTitleWidth = 160.dp
    val bestBattleRankSize = 24.dp
    val bestBattleRankCornerRadius = 4.dp
    val bestBattleTitleLineWidth = 200.dp
    val bestBattleTitleLineHeight = 18.dp
    val bestBattleInfoWidth = 100.dp
    val bestCommentTitleWidth = 160.dp
    val bestCommentLineWidth = 280.dp
    val bestCommentShortLineWidth = 200.dp
    val newBattleCardHeight = 120.dp
    val lineHeightLarge = 20.dp
    val lineHeightMedium = 16.dp
    val lineHeightSmall = 14.dp
}

private const val TRENDING_CARD_COUNT = 2
private const val BEST_BATTLE_ROW_COUNT = 3
private const val BEST_COMMENT_ROW_COUNT = 3
private const val NEW_BATTLE_CARD_COUNT = 2

@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        EditorPickSkeleton()

        Spacer(modifier = Modifier.height(SpacingTokens.s24))
        Column(modifier = Modifier.padding(horizontal = SpacingTokens.s16)) {
            PickeSkeletonLine(
                width = HomeSkeletonDimens.trendingTitleWidth,
                height = HomeSkeletonDimens.sectionTitleHeight
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s12))

            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12)) {
                repeat(TRENDING_CARD_COUNT) {
                    TrendingCardSkeleton()
                }
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s40))
        Column(modifier = Modifier.padding(horizontal = SpacingTokens.s16)) {
            PickeSkeletonLine(
                width = HomeSkeletonDimens.bestBattleTitleWidth,
                height = HomeSkeletonDimens.sectionTitleHeight
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s16))
            repeat(BEST_BATTLE_ROW_COUNT) {
                BestBattleRowSkeleton()
                Spacer(modifier = Modifier.height(SpacingTokens.s16))
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        Column(modifier = Modifier.padding(horizontal = SpacingTokens.s16)) {
            PickeSkeletonLine(
                width = HomeSkeletonDimens.bestCommentSectionTitleWidth,
                height = HomeSkeletonDimens.sectionTitleHeight
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s16))
            repeat(BEST_COMMENT_ROW_COUNT) {
                BestCommentRowSkeleton()
                Spacer(modifier = Modifier.height(SpacingTokens.s16))
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        Column(modifier = Modifier.padding(horizontal = SpacingTokens.s16)) {
            PickeSkeletonLine(
                width = HomeSkeletonDimens.newBattleTitleWidth,
                height = HomeSkeletonDimens.sectionTitleHeight
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s12))
            repeat(NEW_BATTLE_CARD_COUNT) {
                NewBattleCardSkeleton()
                Spacer(modifier = Modifier.height(SpacingTokens.s12))
            }
        }
    }
}

@Composable
private fun EditorPickSkeleton() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PickeSkeletonLine(
                width = HomeSkeletonDimens.editorPickBadgeWidth,
                height = HomeSkeletonDimens.lineHeightMedium
            )
            PickeSkeletonLine(
                width = HomeSkeletonDimens.editorPickCounterWidth,
                height = HomeSkeletonDimens.lineHeightMedium
            )
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(EditorPickCardDefaults.IMAGE_ASPECT_RATIO)
                .shimmer()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16)
        ) {
            PickeSkeletonLine(
                width = HomeSkeletonDimens.editorPickTitleWidth,
                height = HomeSkeletonDimens.lineHeightLarge
            )

            Spacer(modifier = Modifier.height(SpacingTokens.s4))
            PickeSkeletonLine(
                width = HomeSkeletonDimens.editorPickSummaryWidth,
                height = HomeSkeletonDimens.lineHeightMedium
            )

            Spacer(modifier = Modifier.height(SpacingTokens.s4))
            PickeSkeletonLine(
                width = HomeSkeletonDimens.editorPickSummaryShortWidth,
                height = HomeSkeletonDimens.lineHeightMedium
            )

            Spacer(modifier = Modifier.height(SpacingTokens.s8))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PickeSkeletonLine(
                    width = HomeSkeletonDimens.editorPickTagWidth,
                    height = HomeSkeletonDimens.lineHeightSmall
                )
                PickeSkeletonLine(
                    width = HomeSkeletonDimens.editorPickViewCountWidth,
                    height = HomeSkeletonDimens.lineHeightSmall
                )
            }
        }
    }
}

@Composable
private fun TrendingCardSkeleton() {
    Column(modifier = Modifier.width(TrendingBattleCardDefaults.width)) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(TrendingBattleCardDefaults.IMAGE_ASPECT_RATIO)
                .clip(RoundedCornerShape(TrendingBattleCardDefaults.imageCornerRadius))
                .shimmer()
        )
        Spacer(modifier = Modifier.height(SpacingTokens.s12))
        PickeSkeletonLine(
            width = HomeSkeletonDimens.trendingCardTitleWidth,
            height = HomeSkeletonDimens.lineHeightMedium
        )
    }
}

@Composable
private fun BestBattleRowSkeleton() {
    Row(modifier = Modifier.fillMaxWidth()) {
        Spacer(
            modifier = Modifier
                .size(HomeSkeletonDimens.bestBattleRankSize)
                .clip(RoundedCornerShape(HomeSkeletonDimens.bestBattleRankCornerRadius))
                .shimmer()
        )
        
        Spacer(modifier = Modifier.width(SpacingTokens.s16))
        Column(modifier = Modifier.fillMaxWidth()) {
            PickeSkeletonLine(
                width = HomeSkeletonDimens.bestBattleTitleLineWidth,
                height = HomeSkeletonDimens.bestBattleTitleLineHeight
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s8))
            PickeSkeletonLine(
                width = HomeSkeletonDimens.bestBattleInfoWidth,
                height = HomeSkeletonDimens.lineHeightSmall
            )
        }
    }
}

@Composable
private fun BestCommentRowSkeleton() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        PickeSkeletonLine(
            width = HomeSkeletonDimens.bestCommentTitleWidth,
            height = HomeSkeletonDimens.lineHeightSmall
        )
        PickeSkeletonLine(
            width = HomeSkeletonDimens.bestCommentLineWidth,
            height = HomeSkeletonDimens.lineHeightSmall
        )
        PickeSkeletonLine(
            width = HomeSkeletonDimens.bestCommentShortLineWidth,
            height = HomeSkeletonDimens.lineHeightSmall
        )
    }
}

@Composable
private fun NewBattleCardSkeleton() {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(HomeSkeletonDimens.newBattleCardHeight)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .shimmer()
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeSkeletonPreview() {
    PickeTheme {
        HomeSkeleton()
    }
}