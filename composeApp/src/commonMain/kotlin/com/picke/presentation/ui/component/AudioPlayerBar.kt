package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.formatSpeed
import com.picke.presentation.util.formatTime
import com.picke.resources.Res
import com.picke.resources.ic_play
import com.picke.resources.ic_play_back
import com.picke.resources.ic_play_forward
import com.picke.resources.ic_play_stop
import com.picke.resources.ic_replay
import com.picke.resources.scenario_audio_pause
import com.picke.resources.scenario_audio_play
import com.picke.resources.scenario_audio_playback_speed
import com.picke.resources.scenario_audio_replay
import com.picke.resources.scenario_audio_skip_15_seconds
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object AudioPlayerBarDimens {
    val sliderHeight = 20.dp
    val trackHeight = 2.dp
    val thumbSize = 12.dp
    val controlsHeight = 55.dp
    val playButtonWidth = 55.dp
    val playIconWidth = 22.dp
    val playIconHeight = 31.dp
    val sideButtonMinWidth = 40.dp
    val sideButtonRadius = 8.dp
}

object AudioPlayerDefaults {
    val PLAYBACK_SPEEDS = listOf(1.0f, 1.5f, 2.0f, 3.0f)
    const val SKIP_INTERVAL_MS = 15_000L
    const val SYNC_INTERVAL_MS = 100L
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerBar(
    isPlaying: Boolean,
    currentPositionMs: Long,
    totalDurationMs: Long,
    playbackSpeed: Float,
    isForwardEnabled: Boolean,
    onPlayPauseClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onRewindClick: () -> Unit,
    onForwardClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onReplayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.surfaceBeigeDefault)
            .navigationBarsPadding()
            .padding(horizontal = SpacingTokens.s24, vertical = SpacingTokens.s20)
    ) {
        Slider(
            value = if (totalDurationMs > 0) currentPositionMs.toFloat() / totalDurationMs else 0f,
            onValueChange = onSeek,
            modifier = Modifier
                .fillMaxWidth()
                .height(AudioPlayerBarDimens.sliderHeight),
            thumb = {
                Box(
                    modifier = Modifier.height(AudioPlayerBarDimens.sliderHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(AudioPlayerBarDimens.thumbSize)
                            .background(
                                color = PickeTheme.colors.primary500,
                                shape = CircleShape
                            )
                    )
                }
            },
            track = { sliderState ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AudioPlayerBarDimens.sliderHeight),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AudioPlayerBarDimens.trackHeight)
                            .background(PickeTheme.colors.textMuted)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = sliderState.value.coerceIn(0f, 1f))
                            .height(AudioPlayerBarDimens.trackHeight)
                            .background(PickeTheme.colors.primary500)
                    )
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(currentPositionMs),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.bodyXsRegular
            )
            Text(
                text = formatTime(totalDurationMs),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.bodyXsRegular
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(AudioPlayerBarDimens.controlsHeight),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            PlaybackSpeedButton(
                speed = playbackSpeed,
                onClick = onSpeedClick
            )

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(
                    SpacingTokens.s12,
                    Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ControlSkipButton(
                    icon = Res.drawable.ic_play_back,
                    label = stringResource(Res.string.scenario_audio_skip_15_seconds),
                    onClick = onRewindClick
                )

                Box(
                    modifier = Modifier
                        .width(AudioPlayerBarDimens.playButtonWidth)
                        .clip(RoundedCornerShape(RadiusTokens.max))
                        .clickable { onPlayPauseClick() }
                        .padding(vertical = SpacingTokens.s8),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            if (isPlaying) Res.drawable.ic_play_stop else Res.drawable.ic_play
                        ),
                        contentDescription = stringResource(
                            if (isPlaying) Res.string.scenario_audio_pause else Res.string.scenario_audio_play
                        ),
                        modifier = Modifier
                            .width(AudioPlayerBarDimens.playIconWidth)
                            .height(AudioPlayerBarDimens.playIconHeight),
                        tint = PickeTheme.colors.gray600
                    )
                }

                ControlSkipButton(
                    icon = Res.drawable.ic_play_forward,
                    label = stringResource(Res.string.scenario_audio_skip_15_seconds),
                    onClick = onForwardClick,
                    enabled = isForwardEnabled
                )
            }

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(AudioPlayerBarDimens.sideButtonRadius))
                    .clickable { onReplayClick() }
                    .widthIn(min = AudioPlayerBarDimens.sideButtonMinWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_replay),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconLg),
                    tint = PickeTheme.colors.textDefault
                )
                Text(
                    text = stringResource(Res.string.scenario_audio_replay),
                    color = PickeTheme.colors.textMuted,
                    textAlign = TextAlign.Center,
                    style = PickeTheme.typography.bodyXxsMedium
                )
            }
        }
    }
}

@Composable
private fun PlaybackSpeedButton(
    speed: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(AudioPlayerBarDimens.sideButtonRadius))
            .clickable { onClick() }
            .widthIn(min = AudioPlayerBarDimens.sideButtonMinWidth),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = formatSpeed(speed),
            color = PickeTheme.colors.textDefault,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodyLgMedium
        )
        Text(
            text = stringResource(Res.string.scenario_audio_playback_speed),
            color = PickeTheme.colors.textMuted,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

@Composable
private fun ControlSkipButton(
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = null,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            modifier = Modifier.size(ComponentNumberTokens.iconMd),
            tint = if (enabled) PickeTheme.colors.gray600 else PickeTheme.colors.gray200
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s4))
        Text(
            text = label,
            color = if (enabled) PickeTheme.colors.textMuted else PickeTheme.colors.gray200,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AudioPlayerBarPreview() {
    PickeTheme {
        AudioPlayerBar(
            isPlaying = true,
            currentPositionMs = 12,
            totalDurationMs = 40,
            playbackSpeed = 1.0f,
            isForwardEnabled = true,
            onPlayPauseClick = { },
            onSeek = { },
            onRewindClick = { },
            onForwardClick = { },
            onSpeedClick = { },
            onReplayClick = { }
        )
    }
}