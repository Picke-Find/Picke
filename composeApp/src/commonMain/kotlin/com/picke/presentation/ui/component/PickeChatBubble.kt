package com.picke.presentation.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import org.jetbrains.compose.resources.DrawableResource

private object PickeChatBubbleDimens {
    val bubbleMaxWidth = 272.dp
    val playingBarWidth = 2.5.dp
    val playingBarHeights = listOf(6.dp, 10.dp, 15.dp, 10.dp, 6.dp)
}

private const val DIMMED_ALPHA = 0.8f
private const val PLAYING_BAR_MIN_SCALE = 0.6f
private const val PLAYING_BAR_DURATION_MILLIS = 400
private const val PLAYING_BAR_DELAY_MILLIS = 120
private val PLAYING_BAR_MAX_SCALES = listOf(1.1f, 1.3f, 1.6f, 1.3f, 1.1f)

@Composable
fun PickeChatBubble(
    text: String,
    speakerName: String?,
    avatarUrl: String?,
    isLeft: Boolean,
    showAvatarAndName: Boolean,
    modifier: Modifier = Modifier,
    avatarKind: ProfileImageKind = ProfileImageKind.PHILOSOPHER,
    defaultAvatarRes: DrawableResource? = null,
    isPlaying: Boolean = false,
    isDimmed: Boolean = false,
    nameBadge: String? = null,
    onClick: (() -> Unit)? = null
) {
    val bubbleColor =
        if (isLeft) PickeTheme.colors.colorSurfaceWhite else PickeTheme.colors.colorSurfaceBeigeDark

    val bubbleShape = RoundedCornerShape(RadiusTokens.default)
    val bubblePadding = if (isLeft) {
        PaddingValues(horizontal = SpacingTokens.s8, vertical = SpacingTokens.s6)
    } else {
        PaddingValues(SpacingTokens.s8)
    }
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isDimmed) DIMMED_ALPHA else 1f),
        horizontalArrangement = Arrangement.spacedBy(
            space = SpacingTokens.s6,
            alignment = if (isLeft) Alignment.Start else Alignment.End
        ),
        verticalAlignment = Alignment.Top
    ) {
        if (isLeft) {
            PickeChatBubbleAvatar(
                avatarUrl = avatarUrl,
                kind = avatarKind,
                defaultImageRes = defaultAvatarRes,
                isVisible = showAvatarAndName
            )
        }

        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
        ) {
            if (showAvatarAndName) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (speakerName != null) {
                        Text(
                            text = speakerName,
                            color = PickeTheme.colors.colorTextBasic,
                            style = PickeTheme.typography.bodySmSemiBold
                        )
                    }
                    if (nameBadge != null) {
                        PickeChatBubbleNameBadge(text = nameBadge)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isLeft && isPlaying) {
                    PickeChatBubblePlayingIndicator()
                }
                Text(
                    text = text,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = PickeChatBubbleDimens.bubbleMaxWidth)
                        .fillMaxWidth()
                        .then(clickModifier)
                        .background(bubbleColor, bubbleShape)
                        .border(
                            width = ComponentNumberTokens.borderWidthRegular,
                            color = PickeTheme.colors.colorBorderBeige,
                            shape = bubbleShape
                        )
                        .padding(bubblePadding),
                    color = PickeTheme.colors.colorTextBody,
                    style = PickeTheme.typography.bodyXsRegular
                )
                if (isLeft && isPlaying) {
                    PickeChatBubblePlayingIndicator()
                }
            }
        }

        if (!isLeft) {
            PickeChatBubbleAvatar(
                avatarUrl = avatarUrl,
                kind = avatarKind,
                defaultImageRes = defaultAvatarRes,
                isVisible = showAvatarAndName
            )
        }
    }
}

@Composable
private fun PickeChatBubbleAvatar(
    avatarUrl: String?,
    kind: ProfileImageKind,
    defaultImageRes: DrawableResource?,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val size = if (kind == ProfileImageKind.CHARACTER) {
        ComponentNumberTokens.avatarSm
    } else {
        ComponentNumberTokens.avatarMd
    }

    if (isVisible) {
        ProfileImage(
            imageUrl = avatarUrl,
            size = size,
            modifier = modifier,
            kind = kind,
            defaultImageRes = defaultImageRes
        )
    } else {
        Spacer(modifier = modifier.width(size))
    }
}

@Composable
private fun PickeChatBubbleNameBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .background(PickeTheme.colors.primary50, RoundedCornerShape(RadiusTokens.default))
            .padding(horizontal = SpacingTokens.s4, vertical = SpacingTokens.s2),
        color = PickeTheme.colors.badgeFilledText,
        style = PickeTheme.typography.captionMdSemiBold
    )
}

@Composable
private fun PickeChatBubblePlayingIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "audio_bars")
    val barScales = PickeChatBubbleDimens.playingBarHeights.indices.map { index ->
        infiniteTransition.animateFloat(
            initialValue = PLAYING_BAR_MIN_SCALE,
            targetValue = PLAYING_BAR_MAX_SCALES[index],
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PLAYING_BAR_DURATION_MILLIS,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(offsetMillis = index * PLAYING_BAR_DELAY_MILLIS)
            ),
            label = "scale_${index + 1}"
        )
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PickeChatBubbleDimens.playingBarHeights.forEachIndexed { index, barHeight ->
            Box(
                modifier = Modifier
                    .size(width = PickeChatBubbleDimens.playingBarWidth, height = barHeight)
                    .scale(scaleX = 1f, scaleY = barScales[index].value)
                    .background(
                        PickeTheme.colors.primary500,
                        RoundedCornerShape(RadiusTokens.max)
                    )
            )
        }
    }
}

@Preview(name = "왼쪽 화자 · 재생 중", showBackground = true)
@Composable
private fun PickeChatBubbleLeftPreview() {
    PickeTheme {
        Column(
            modifier = Modifier.padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
        ) {
            PickeChatBubble(
                text = "모든 사물은 그에 걸맞은 목적과 형상을 가지고 있습니다.",
                speakerName = "플라톤",
                avatarUrl = null,
                isLeft = true,
                showAvatarAndName = true,
                isPlaying = true
            )
            PickeChatBubble(
                text = "사물의 본질을 왜곡하는 것은 진리를 모독하는 행위입니다.",
                speakerName = "플라톤",
                avatarUrl = null,
                isLeft = true,
                showAvatarAndName = false,
                isDimmed = true
            )
        }
    }
}

@Preview(name = "이름 배지", showBackground = true)
@Composable
private fun PickeChatBubbleNameBadgePreview() {
    PickeTheme {
        PickeChatBubble(
            text = "모든 사물은 그에 걸맞은 목적과 형상을 가지고 있습니다.",
            speakerName = "플라톤",
            avatarUrl = null,
            isLeft = true,
            showAvatarAndName = true,
            modifier = Modifier.padding(SpacingTokens.s16),
            nameBadge = "AI"
        )
    }
}

@Preview(name = "오른쪽 화자", showBackground = true)
@Composable
private fun PickeChatBubbleRightPreview() {
    PickeTheme {
        PickeChatBubble(
            text = "하지만 사물은 그저 그곳에 존재할 뿐입니다.",
            speakerName = "사르트르",
            avatarUrl = null,
            isLeft = false,
            showAvatarAndName = true,
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}