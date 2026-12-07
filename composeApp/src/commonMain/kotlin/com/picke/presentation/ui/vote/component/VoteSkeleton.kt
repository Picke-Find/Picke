package com.picke.presentation.ui.vote.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.PickeVersusBadgeDefaults
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.ui.vote.model.VoteType
import com.picke.presentation.ui.vote.model.voteScreenStyle

private object VoteSkeletonDimens {
    val tagWidth = 48.dp
    val tagHeight = 20.dp
    val titleLineHeight = 28.dp
    val titleFirstLineWidth = 220.dp
    val titleSecondLineWidth = 160.dp
    val descriptionWidth = 240.dp
    val descriptionHeight = 16.dp
    val optionTitleWidth = 60.dp
    val optionTitleHeight = 20.dp
    val optionRepresentativeWidth = 40.dp
    val optionRepresentativeHeight = 14.dp
}

@Composable
fun VoteSkeleton(
    voteType: VoteType,
    modifier: Modifier = Modifier
) {
    val style = voteScreenStyle(voteType)
    val shimmerBase = style.shimmerBaseColor
    val shimmerHighlight = style.shimmerHighlightColor

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(style.containerColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .shimmer(baseColor = shimmerBase, highlightColor = shimmerHighlight)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = SpacingTokens.s16)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                    repeat(2) {
                        PickeSkeletonLine(
                            width = VoteSkeletonDimens.tagWidth,
                            height = VoteSkeletonDimens.tagHeight,
                            baseColor = shimmerBase,
                            highlightColor = shimmerHighlight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(SpacingTokens.s20))
                PickeSkeletonLine(
                    width = VoteSkeletonDimens.titleFirstLineWidth,
                    height = VoteSkeletonDimens.titleLineHeight,
                    baseColor = shimmerBase,
                    highlightColor = shimmerHighlight
                )

                Spacer(modifier = Modifier.height(SpacingTokens.s8))
                PickeSkeletonLine(
                    width = VoteSkeletonDimens.titleSecondLineWidth,
                    height = VoteSkeletonDimens.titleLineHeight,
                    baseColor = shimmerBase,
                    highlightColor = shimmerHighlight
                )

                Spacer(modifier = Modifier.height(SpacingTokens.s12))
                PickeSkeletonLine(
                    width = VoteSkeletonDimens.descriptionWidth,
                    height = VoteSkeletonDimens.descriptionHeight,
                    baseColor = shimmerBase,
                    highlightColor = shimmerHighlight
                )
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s40))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.s16),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
            ) {
                repeat(2) {
                    VoteOptionCardSkeleton(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .size(PickeVersusBadgeDefaults.size)
                    .clip(CircleShape)
                    .shimmer(baseColor = shimmerBase, highlightColor = shimmerHighlight)
            )
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = SpacingTokens.s16, end = SpacingTokens.s16, bottom = SpacingTokens.s20)
                .height(ComponentNumberTokens.buttonPrimaryLargeHeight)
                .clip(RoundedCornerShape(RadiusTokens.default))
                .shimmer(baseColor = shimmerBase, highlightColor = shimmerHighlight)
        )
    }
}

@Composable
private fun VoteOptionCardSkeleton(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .clip(shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .background(PickeTheme.colors.colorElementBeigeLight)
            .padding(horizontal = SpacingTokens.s12, vertical = SpacingTokens.s8),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(
            modifier = Modifier
                .size(ComponentNumberTokens.avatarMd)
                .clip(CircleShape)
                .shimmer()
        )
        Spacer(modifier = Modifier.height(SpacingTokens.s12))
        PickeSkeletonLine(
            width = VoteSkeletonDimens.optionTitleWidth,
            height = VoteSkeletonDimens.optionTitleHeight
        )
        Spacer(modifier = Modifier.height(SpacingTokens.s2))
        PickeSkeletonLine(
            width = VoteSkeletonDimens.optionRepresentativeWidth,
            height = VoteSkeletonDimens.optionRepresentativeHeight
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VoteSkeletonPreview() {
    PickeTheme {
        VoteSkeleton(voteType = VoteType.PRE)
    }
}

@Preview(name = "최종 투표", showBackground = true)
@Composable
private fun VoteSkeletonPostPreview() {
    PickeTheme {
        VoteSkeleton(voteType = VoteType.POST)
    }
}