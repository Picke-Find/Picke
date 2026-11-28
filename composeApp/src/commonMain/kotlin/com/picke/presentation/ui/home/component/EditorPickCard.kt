package com.picke.presentation.ui.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.SubcomposeAsyncImage
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.home.model.HomeEditorPickUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.home_best_battle_tag
import com.picke.resources.ic_eye
import com.picke.resources.ic_versus
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal object EditorPickCardDefaults {
    const val IMAGE_ASPECT_RATIO = 1.8f
}

private const val IMAGE_DIM_ALPHA = 0.3f
private const val TEXT_SHADOW_OFFSET = 2f
private const val TEXT_SHADOW_BLUR_RADIUS = 4f
private const val SUMMARY_LINES = 2
private const val SUMMARY_LINE_HEIGHT_RATIO = 1.4f

@Composable
fun EditorPickCard(
    item: HomeEditorPickUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: 토큰 동기화 - 에디터 픽 배너 검정(#000000)
    val bannerBlack = PickeTheme.colors.gray900
    // TODO: 토큰 동기화 - 에디터 픽 배너 흰색(#FFFFFF)
    val bannerWhite = PickeTheme.colors.textInverse
    val summaryStyle = PickeTheme.typography.captionLgMedium

    val tagTexts = item.tags.map { tag -> stringResource(Res.string.home_best_battle_tag, tag) }

    val optionTextStyle = PickeTheme.typography.headingSm.copy(
        shadow = Shadow(
            color = bannerBlack,
            offset = Offset(x = TEXT_SHADOW_OFFSET, y = TEXT_SHADOW_OFFSET),
            blurRadius = TEXT_SHADOW_BLUR_RADIUS
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(EditorPickCardDefaults.IMAGE_ASPECT_RATIO)
        ) {
            SubcomposeAsyncImage(
                model = item.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .shimmer(
                                baseColor = PickeTheme.colors.gray600,
                                highlightColor = PickeTheme.colors.gray400
                            )
                    )
                },
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bannerBlack.copy(alpha = IMAGE_DIM_ALPHA))
            )

            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s16),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.optionATitle,
                    color = bannerWhite,
                    style = optionTextStyle
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_versus),
                    contentDescription = null,
                    tint = bannerWhite
                )
                Text(
                    text = item.optionBTitle,
                    color = bannerWhite,
                    style = optionTextStyle
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16)
        ) {
            Text(
                text = item.title,
                color = bannerWhite,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.headingSm
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s4))
            Text(
                text = item.summary,
                color = PickeTheme.colors.gray400,
                lineHeight = summaryStyle.fontSize * SUMMARY_LINE_HEIGHT_RATIO,
                overflow = TextOverflow.Ellipsis,
                maxLines = SUMMARY_LINES,
                minLines = SUMMARY_LINES,
                style = summaryStyle
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s8))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tagTexts.joinToString(" "),
                    color = PickeTheme.colors.textMuted,
                    style = summaryStyle
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_eye),
                        contentDescription = null,
                        modifier = Modifier.size(ComponentNumberTokens.iconSm),
                        tint = PickeTheme.colors.gray400
                    )
                    Spacer(modifier = Modifier.width(SpacingTokens.s4))
                    Text(
                        text = item.viewCountText,
                        color = PickeTheme.colors.textMuted,
                        style = summaryStyle
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditorPickCardPreview() {
    PickeTheme {
        EditorPickCard(
            item = DummyData.dummyEditorPicks.first(),
            onClick = {}
        )
    }
}