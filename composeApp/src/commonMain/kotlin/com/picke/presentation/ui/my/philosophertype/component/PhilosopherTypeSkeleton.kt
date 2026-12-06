package com.picke.presentation.ui.my.philosophertype.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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

private object PhilosopherTypeSkeletonDimens {
    val headerCardHeight = 360.dp
    val headerTitleWidth = 100.dp
    val headerNameWidth = 120.dp
    val headerNameHeight = 28.dp
    val headerDescriptionWidth = 240.dp
    val headerDescriptionShortWidth = 200.dp
    val headerTagWidth = 56.dp
    val sectionTitleWidth = 80.dp
    val lineHeight = 16.dp
    val traitCardHeight = 300.dp
    val reportCardHeight = 240.dp
    val matchCardHeight = 180.dp
}

private const val HEADER_TAG_COUNT = 3
private const val MATCH_CARD_COUNT = 2

@Composable
fun PhilosopherTypeSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)
    ) {
        HeaderSkeleton()

        SectionSkeleton {
            SkeletonBlock(height = PhilosopherTypeSkeletonDimens.traitCardHeight)
        }

        SectionSkeleton {
            SkeletonBlock(height = PhilosopherTypeSkeletonDimens.reportCardHeight)
        }

        SectionSkeleton {
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                repeat(MATCH_CARD_COUNT) {
                    SkeletonBlock(
                        height = PhilosopherTypeSkeletonDimens.matchCardHeight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(PhilosopherTypeSkeletonDimens.headerCardHeight)
            .padding(horizontal = SpacingTokens.s24, vertical = SpacingTokens.s16)
            .padding(vertical = SpacingTokens.s20),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s24),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PickeSkeletonLine(
                width = PhilosopherTypeSkeletonDimens.headerTitleWidth,
                height = PhilosopherTypeSkeletonDimens.lineHeight
            )
            PickeSkeletonLine(
                width = PhilosopherTypeSkeletonDimens.headerNameWidth,
                height = PhilosopherTypeSkeletonDimens.headerNameHeight
            )
        }

        Box(
            modifier = Modifier
                .size(ComponentNumberTokens.avatarLg)
                .clip(CircleShape)
                .shimmer()
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PickeSkeletonLine(
                width = PhilosopherTypeSkeletonDimens.headerDescriptionWidth,
                height = PhilosopherTypeSkeletonDimens.lineHeight
            )
            PickeSkeletonLine(
                width = PhilosopherTypeSkeletonDimens.headerDescriptionShortWidth,
                height = PhilosopherTypeSkeletonDimens.lineHeight
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            repeat(HEADER_TAG_COUNT) {
                PickeSkeletonLine(
                    width = PhilosopherTypeSkeletonDimens.headerTagWidth,
                    height = PhilosopherTypeSkeletonDimens.lineHeight
                )
            }
        }
    }
}

@Composable
private fun SectionSkeleton(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        PickeSkeletonLine(
            width = PhilosopherTypeSkeletonDimens.sectionTitleWidth,
            height = PhilosopherTypeSkeletonDimens.lineHeight
        )

        content()
    }
}

@Composable
private fun SkeletonBlock(
    height: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .shimmer()
    )
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun PhilosopherTypeSkeletonPreview() {
    PickeTheme {
        PhilosopherTypeSkeleton(modifier = Modifier.padding(SpacingTokens.s16))
    }
}