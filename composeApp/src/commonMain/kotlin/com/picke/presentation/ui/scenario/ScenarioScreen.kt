package com.picke.presentation.ui.scenario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.picke.presentation.audio.rememberAudioPlayerFactory
import com.picke.presentation.ui.component.AudioPlayerBar
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioUiState
import com.picke.presentation.ui.scenario.model.toUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.scenario_audio_load_error
import com.picke.resources.scenario_test_finished
import com.picke.resources.scenario_test_loading
import com.picke.resources.scenario_test_start
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScenarioScreen(modifier: Modifier = Modifier) {
    val createAudioPlayer = rememberAudioPlayerFactory()
    val viewModel = viewModel { ScenarioViewModel(createAudioPlayer()) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onScreenStopped()
    }

    ScenarioContent(
        uiState = uiState,
        onStartClick = viewModel::loadScenario,
        onOptionClick = viewModel::selectOption,
        onPlayPauseClick = viewModel::togglePlayPause,
        onSeek = viewModel::seekToPosition,
        onRewindClick = viewModel::seekRewind,
        onForwardClick = viewModel::seekForward,
        onSpeedClick = viewModel::cyclePlaybackSpeed,
        onReplayClick = viewModel::replayFromStart,
        modifier = modifier
    )
}

@Composable
private fun ScenarioContent(
    uiState: ScenarioUiState,
    onStartClick: () -> Unit,
    onOptionClick: (ScenarioOptionUiModel) -> Unit,
    onPlayPauseClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onRewindClick: () -> Unit,
    onForwardClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onReplayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = PickeTheme.colors.buttonPrimaryBackgroundDefault,
        contentColor = PickeTheme.colors.buttonPrimaryTextDefault
    )

    val isStarted = uiState.currentNodeId.isNotEmpty()
    val buttonShape = RoundedCornerShape(RadiusTokens.default)

    Scaffold(
        modifier = modifier,
        bottomBar = {
            AudioPlayerBar(
                isPlaying = uiState.isPlaying,
                currentPositionMs = uiState.currentPositionMs,
                totalDurationMs = uiState.totalDurationMs,
                playbackSpeed = uiState.playbackSpeed,
                isForwardEnabled = uiState.isForwardEnabled,
                onPlayPauseClick = onPlayPauseClick,
                onSeek = onSeek,
                onRewindClick = onRewindClick,
                onForwardClick = onForwardClick,
                onSpeedClick = onSpeedClick,
                onReplayClick = onReplayClick
            )
        },
        containerColor = PickeTheme.colors.surfaceBeigeDefault
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(
                SpacingTokens.s12,
                Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isStarted) {
                Text(
                    text = uiState.currentNodeId,
                    color = PickeTheme.colors.textDefault,
                    style = PickeTheme.typography.bodySmMedium
                )
            } else if (uiState.isLoading) {
                Text(
                    text = stringResource(Res.string.scenario_test_loading),
                    color = PickeTheme.colors.textMuted,
                    style = PickeTheme.typography.bodySmMedium
                )
            } else {
                Button(
                    onClick = onStartClick,
                    shape = buttonShape,
                    colors = buttonColors
                ) {
                    Text(
                        text = stringResource(Res.string.scenario_test_start),
                        style = PickeTheme.typography.bodySmMedium
                    )
                }
            }

            if (uiState.showAudioError) {
                Text(
                    text = stringResource(Res.string.scenario_audio_load_error),
                    color = PickeTheme.colors.textMuted,
                    style = PickeTheme.typography.bodySmMedium
                )
            }

            if (uiState.showOptions) {
                uiState.interactiveOptions.forEach { option ->
                    Button(
                        onClick = { onOptionClick(option) },
                        shape = buttonShape,
                        colors = buttonColors
                    ) {
                        Text(
                            text = option.label,
                            style = PickeTheme.typography.bodySmMedium
                        )
                    }
                }
            }

            if (uiState.showFinalVoteDialog) {
                Text(
                    text = stringResource(Res.string.scenario_test_finished),
                    color = PickeTheme.colors.textDefault,
                    style = PickeTheme.typography.bodySmMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScenarioContentPreview() {
    val scenario = DummyData.dummyScenarioBoard.toUiModel()
    val node = scenario.nodes.values.first { it.interactiveOptions.isNotEmpty() }

    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                currentPositionMs = 86_000L,
                totalDurationMs = 131_000L,
                interactiveOptions = node.interactiveOptions,
                currentNodeId = node.nodeId,
                showOptions = true
            ),
            onStartClick = {},
            onOptionClick = {},
            onPlayPauseClick = {},
            onSeek = {},
            onRewindClick = {},
            onForwardClick = {},
            onSpeedClick = {},
            onReplayClick = {}
        )
    }
}