package com.picke.presentation.ui.scenario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.audio.AudioPlayer
import com.picke.presentation.audio.rememberAudioPlayerFactory
import com.picke.presentation.ui.component.AudioPlayerBar
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeChatSkeleton
import com.picke.presentation.ui.component.PickeErrorBanner
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.scenario.component.ScenarioChatBubble
import com.picke.presentation.ui.scenario.model.ScenarioUiAction
import com.picke.presentation.ui.scenario.model.ScenarioUiEvent
import com.picke.presentation.ui.scenario.model.ScenarioUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.scenario_audio_load_error
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private object ScenarioScreenDimens {
    val speakerGroupSpacing = 14.dp
}

@Composable
fun ScenarioScreen(
    onNavigateBack: () -> Unit,
    onNavigateToNextStep: (Long) -> Unit,
    modifier: Modifier = Modifier,
    createAudioPlayer: () -> AudioPlayer = rememberAudioPlayerFactory(),
    viewModel: ScenarioViewModel = koinViewModel(parameters = { parametersOf(createAudioPlayer()) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ScenarioUiEvent.NavigateBack -> onNavigateBack()

                is ScenarioUiEvent.NavigateToNextStep -> onNavigateToNextStep(event.battleId)

                ScenarioUiEvent.ShowLoadFailedToast -> {
                    toastState.show(getString(Res.string.toast_load_failed))
                }
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onAction(ScenarioUiAction.ScreenStop)
    }

    ScenarioContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ScenarioContent(
    uiState: ScenarioUiState,
    onAction: (ScenarioUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val title = uiState.title
    val onBackClick: (() -> Unit)? = if (isScenarioBackButtonVisible()) {
        { onAction(ScenarioUiAction.BackClick) }
    } else {
        null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                modifier = Modifier.statusBarsPadding(),
                title = title?.let { PickeTopAppBarTitle.Center(it) },
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            AudioPlayerBar(
                isPlaying = uiState.isPlaying,
                currentPositionMs = uiState.currentPositionMs,
                totalDurationMs = uiState.totalDurationMs,
                playbackSpeed = uiState.playbackSpeed,
                isForwardEnabled = uiState.isForwardEnabled,
                onPlayPauseClick = { onAction(ScenarioUiAction.PlayPauseClick) },
                onSeek = { ratio -> onAction(ScenarioUiAction.Seek(ratio)) },
                onRewindClick = { onAction(ScenarioUiAction.RewindClick) },
                onForwardClick = { onAction(ScenarioUiAction.ForwardClick) },
                onSpeedClick = { onAction(ScenarioUiAction.SpeedClick) },
                onReplayClick = { onAction(ScenarioUiAction.ReplayClick) }
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                PickeChatSkeleton()
            } else if (title != null) {
                ScenarioScriptSection(
                    uiState = uiState,
                    onScriptClick = { startTimeMs ->
                        onAction(ScenarioUiAction.ScriptClick(startTimeMs))
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                PickeLoadFailedSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingTokens.s16)
                )
            }

            if (uiState.isAudioErrorVisible) {
                PickeErrorBanner(
                    message = stringResource(Res.string.scenario_audio_load_error),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = SpacingTokens.s16)
                )
            }
        }
    }
}

@Composable
private fun ScenarioScriptSection(
    uiState: ScenarioUiState,
    onScriptClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val revealedScripts = uiState.scripts.take(uiState.lastRevealedScriptIndex + 1)
    val displayScripts = uiState.pastScripts + revealedScripts

    LaunchedEffect(uiState.activeScriptIndex, uiState.activePastScriptIndex, uiState.pastScripts.size) {
        val targetIndex = if (uiState.activeScriptIndex >= 0) {
            uiState.pastScripts.size + uiState.activeScriptIndex
        } else {
            uiState.activePastScriptIndex
        }
        if (targetIndex in displayScripts.indices) listState.animateScrollToItem(targetIndex)
    }

    LazyColumn(
        modifier = modifier.padding(horizontal = SpacingTokens.s16),
        state = listState,
        contentPadding = PaddingValues(top = SpacingTokens.s24, bottom = SpacingTokens.s40),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
    ) {
        itemsIndexed(displayScripts) { index, script ->
            val isPastScript = index < uiState.pastScripts.size
            val isActiveScript = if (isPastScript) {
                index == uiState.activePastScriptIndex
            } else {
                index - uiState.pastScripts.size == uiState.activeScriptIndex
            }
            val showAvatarAndName =
                index == 0 || displayScripts[index - 1].speakerType != script.speakerType

            if (showAvatarAndName && index > 0) {
                Spacer(modifier = Modifier.height(ScenarioScreenDimens.speakerGroupSpacing))
            }
            ScenarioChatBubble(
                script = script,
                isActive = uiState.isPlaying && isActiveScript,
                showAvatarAndName = showAvatarAndName,
                onClick = { if (!isPastScript) onScriptClick(script.startTimeMs) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScenarioContentPreview() {
    val scripts = DummyData.dummyScripts

    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                isLoading = false,
                title = "평생 한 가지 음식만 먹어야 한다면?",
                scripts = scripts,
                isPlaying = true,
                currentPositionMs = 17_500L,
                maxListenedPositionMs = 17_500L,
                totalDurationMs = 131_000L
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun ScenarioContentLoadingPreview() {
    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(),
            onAction = {}
        )
    }
}