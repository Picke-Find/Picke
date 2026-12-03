package com.picke.presentation.ui.explore.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.explore.model.ExploreUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.home_audio_minutes
import com.picke.resources.home_best_battle_tag
import com.picke.resources.ic_clock
import com.picke.resources.ic_eye
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object ExploreCardDimens {
    val thumbnailWidth = 76.dp
    val thumbnailHeight = 105.dp
    val tagMinHeight = 20.dp
}

private const val SUMMARY_MAX_LINES = 2

@Composable
fun ExploreCard(
    item: ExploreUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tag = item.tags.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            SubcomposeAsyncImage(
                model = item.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(
                        width = ExploreCardDimens.thumbnailWidth,
                        height = ExploreCardDimens.thumbnailHeight
                    )
                    .clip(RoundedCornerShape(RadiusTokens.default))
                    .background(PickeTheme.colors.backgroundBeige),
                loading = {
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .shimmer()
                    )
                },
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = ExploreCardDimens.thumbnailHeight),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    if (tag != null) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = ExploreCardDimens.tagMinHeight)
                                .background(
                                    color = PickeTheme.colors.colorElementBeige,
                                    shape = RoundedCornerShape(RadiusTokens.default)
                                )
                                .padding(horizontal = SpacingTokens.s4),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.home_best_battle_tag, tag),
                                color = PickeTheme.colors.colorTextPrimary,
                                style = PickeTheme.typography.bodyXxsSemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(SpacingTokens.s6))
                    }
                    Text(
                        text = item.title,
                        color = PickeTheme.colors.colorTextBasic,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = PickeTheme.typography.bodySmSemiBold
                    )

                    Spacer(modifier = Modifier.height(SpacingTokens.s8))
                    Text(
                        text = item.summary,
                        modifier = Modifier.padding(horizontal = SpacingTokens.s2),
                        color = PickeTheme.colors.colorTextMuted,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = SUMMARY_MAX_LINES,
                        style = PickeTheme.typography.bodyXsRegular
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExploreCardInfo(
                        icon = Res.drawable.ic_clock,
                        text = stringResource(Res.string.home_audio_minutes, item.audioMinutesText)
                    )
                    ExploreCardInfo(
                        icon = Res.drawable.ic_eye,
                        text = item.viewCountText
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeige
        )
    }
}

@Composable
private fun ExploreCardInfo(
    icon: DrawableResource,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = PickeTheme.colors.colorTextMuted
        )
        Text(
            text = text,
            color = PickeTheme.colors.colorTextMuted,
            style = PickeTheme.typography.captionLgMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreCardPreview() {
    PickeTheme {
        ExploreCard(
            item = DummyData.dummyExploreBattles.first(),
            onClick = {}
        )
    }
}