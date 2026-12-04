package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object PickeCommentCardSkeletonDimens {
    val nicknameWidth = 72.dp
    val nicknameHeight = 16.dp
    val timeWidth = 40.dp
    val timeHeight = 12.dp
    val badgeWidth = 64.dp
    val badgeHeight = 20.dp
    val contentFirstLineWidth = 260.dp
    val contentSecondLineWidth = 200.dp
    val contentLineHeight = 16.dp
    val countWidth = 40.dp
    val countHeight = 16.dp
}

@Composable
fun PickeCommentCardSkeleton(
    modifier: Modifier = Modifier,
    style: PickeCommentCardStyle = PickeCommentCardStyle.DIVIDER
) {
    val appearance = style.appearance()

    val outlineModifier = if (appearance.border != null) {
        Modifier
            .background(PickeTheme.colors.colorSurfaceWhite, appearance.shape)
            .border(appearance.border, appearance.shape)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(outlineModifier)
    ) {
        Column(
            modifier = Modifier.padding(appearance.contentPadding),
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
                        width = PickeCommentCardSkeletonDimens.nicknameWidth,
                        height = PickeCommentCardSkeletonDimens.nicknameHeight
                    )
                    PickeSkeletonLine(
                        width = PickeCommentCardSkeletonDimens.timeWidth,
                        height = PickeCommentCardSkeletonDimens.timeHeight
                    )
                }

                PickeSkeletonLine(
                    width = PickeCommentCardSkeletonDimens.badgeWidth,
                    height = PickeCommentCardSkeletonDimens.badgeHeight
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                PickeSkeletonLine(
                    width = PickeCommentCardSkeletonDimens.contentFirstLineWidth,
                    height = PickeCommentCardSkeletonDimens.contentLineHeight
                )
                PickeSkeletonLine(
                    width = PickeCommentCardSkeletonDimens.contentSecondLineWidth,
                    height = PickeCommentCardSkeletonDimens.contentLineHeight
                )
            }

            PickeSkeletonLine(
                width = PickeCommentCardSkeletonDimens.countWidth,
                height = PickeCommentCardSkeletonDimens.countHeight
            )
        }

        if (appearance.hasDivider) {
            HorizontalDivider(
                thickness = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorDividerBeige
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeCommentCardSkeletonPreview() {
    PickeTheme {
        PickeCommentCardSkeleton()
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeCommentCardSkeletonOutlinedPreview() {
    PickeTheme {
        Column(
            modifier = Modifier
                .background(PickeTheme.colors.backgroundBeige)
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
        ) {
            repeat(2) {
                PickeCommentCardSkeleton(style = PickeCommentCardStyle.OUTLINED)
            }
        }
    }
}