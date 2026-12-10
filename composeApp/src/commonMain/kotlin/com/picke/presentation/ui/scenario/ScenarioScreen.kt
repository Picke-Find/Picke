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
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeChatSkeleton
import com.picke.presentation.ui.component.PickeErrorBanner
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.scenario.component.ScenarioChatBubble
import com.picke.presentation.ui.scenario.component.ScenarioOptionSelector
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioUiAction
import com.picke.presentation.ui.scenario.model.ScenarioUiEvent
import com.picke.presentation.ui.scenario.model.ScenarioUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.scenario_audio_load_error
import com.picke.resources.scenario_final_vote_dialog_confirm
import com.picke.resources.scenario_final_vote_dialog_dismiss
import com.picke.resources.scenario_final_vote_dialog_message
import com.picke.resources.scenario_go_to_final_vote
import com.picke.resources.toast_action_failed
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
    onNavigateToClassPostVote: (Long) -> Unit,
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

                is ScenarioUiEvent.NavigateToClassPostVote -> onNavigateToClassPostVote(event.classId)

                ScenarioUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ScenarioUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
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
            when {
                uiState.isLoading -> PickeChatSkeleton()

                title != null -> {
                    ScenarioScriptSection(
                        uiState = uiState,
                        onScriptClick = { startTimeMs ->
                            onAction(ScenarioUiAction.ScriptClick(startTimeMs))
                        },
                        onOptionConfirm = { option ->
                            onAction(ScenarioUiAction.OptionConfirm(option))
                        },
                        onFinalVoteClick = { onAction(ScenarioUiAction.FinalVoteClick) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    PickeLoadFailedSection(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpacingTokens.s16)
                    )
                }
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

    if (uiState.isFinalVoteDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.scenario_final_vote_dialog_message),
            onConfirm = { onAction(ScenarioUiAction.ReviewConfirm) },
            onDismiss = { onAction(ScenarioUiAction.FinalVoteConfirm) },
            confirmText = stringResource(Res.string.scenario_final_vote_dialog_confirm),
            dismissText = stringResource(Res.string.scenario_final_vote_dialog_dismiss),
            style = PickeConfirmDialogStyle.HEADING,
            onDismissRequest = { onAction(ScenarioUiAction.FinalVoteDialogDismiss) }
        )
    }
}

@Composable
private fun ScenarioScriptSection(
    uiState: ScenarioUiState,
    onScriptClick: (Long) -> Unit,
    onOptionConfirm: (ScenarioOptionUiModel) -> Unit,
    onFinalVoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val revealedScripts = uiState.scripts.take(uiState.lastRevealedScriptIndex + 1)
    val displayScripts = uiState.pastScripts + revealedScripts

    LaunchedEffect(uiState.isOptionSelectorVisible) {
        if (uiState.isOptionSelectorVisible) listState.animateScrollToItem(displayScripts.size)
    }

    LaunchedEffect(
        uiState.activeScriptIndex,
        uiState.activePastScriptIndex,
        uiState.pastScripts.size,
        uiState.isOptionSelectorVisible
    ) {
        if (uiState.isOptionSelectorVisible) return@LaunchedEffect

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
            val isNewSpeaker =
                index == 0 || displayScripts[index - 1].speakerType != script.speakerType
            val isAfterChoice = uiState.pastChoices.any { it.scriptIndex == index - 1 }
            val showAvatarAndName = isNewSpeaker || isAfterChoice
            val pastChoice = uiState.pastChoices.find { it.scriptIndex == index }

            if (showAvatarAndName && index > 0) {
                Spacer(modifier = Modifier.height(ScenarioScreenDimens.speakerGroupSpacing))
            }
            ScenarioChatBubble(
                script = script,
                isActive = uiState.isPlaying && isActiveScript,
                showAvatarAndName = showAvatarAndName,
                onClick = { if (!isPastScript) onScriptClick(script.startTimeMs) }
            )

            if (pastChoice != null) {
                ScenarioOptionSelector(
                    options = pastChoice.options,
                    selectedOptionId = pastChoice.selectedOptionId,
                    onOptionConfirm = {}
                )
            }
        }

        if (uiState.isOptionSelectorVisible) {
            item {
                ScenarioOptionSelector(
                    options = uiState.interactiveOptions,
                    selectedOptionId = null,
                    onOptionConfirm = onOptionConfirm,
                    isConfirmEnabled = uiState.isOptionConfirmEnabled
                )
            }
        }

        if (uiState.isFinished) {
            item {
                PickeButton(
                    text = stringResource(Res.string.scenario_go_to_final_vote),
                    onClick = onFinalVoteClick,
                    modifier = Modifier.padding(top = SpacingTokens.s24),
                    enabled = !uiState.isRequesting,
                    minHeight = ComponentNumberTokens.buttonPrimaryMediumHeight,
                    textStyle = PickeTheme.typography.bodyXsSemiBold
                )
            }
        }
    }
}

@Preview(name = "재생 중", showBackground = true)
@Composable
private fun ScenarioContentPreview() {
    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                isLoading = false,
                title = "평생 한 가지 음식만 먹어야 한다면?",
                scripts = DummyData.dummyScripts,
                currentNodeId = "1",
                nodeEndTimeMs = 21_000L,
                isPlaying = true,
                currentPositionMs = 11_000L,
                maxListenedPositionMs = 11_000L,
                totalDurationMs = 131_000L
            ),
            onAction = {}
        )
    }
}

@Preview(name = "선택지 표시", showBackground = true)
@Composable
private fun ScenarioContentOptionSelectorPreview() {
    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                isLoading = false,
                title = "평생 한 가지 음식만 먹어야 한다면?",
                scripts = DummyData.dummyScripts,
                interactiveOptions = DummyData.dummyPastChoice.options,
                currentNodeId = "1",
                nodeEndTimeMs = 21_000L,
                currentPositionMs = 21_000L,
                maxListenedPositionMs = 21_000L,
                totalDurationMs = 131_000L
            ),
            onAction = {}
        )
    }
}

@Preview(name = "선택한 뒤 다음 노드", showBackground = true)
@Composable
private fun ScenarioContentAfterChoicePreview() {
    val pastScripts = DummyData.dummyScripts
    val nextScript = pastScripts.last().copy(
        scriptId = "5",
        startTimeMs = 21_000L,
        displayText = "게다가 짜장면은 식어도 맛있습니다."
    )

    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                isLoading = false,
                title = "평생 한 가지 음식만 먹어야 한다면?",
                pastScripts = pastScripts,
                pastChoices = listOf(DummyData.dummyPastChoice),
                scripts = listOf(nextScript),
                currentNodeId = "2",
                nodeEndTimeMs = 40_000L,
                isPlaying = true,
                currentPositionMs = 22_000L,
                maxListenedPositionMs = 22_000L,
                totalDurationMs = 131_000L,
                playbackSpeed = 1.5f
            ),
            onAction = {}
        )
    }
}

@Preview(name = "끝난 뒤 다시 듣기", showBackground = true)
@Composable
private fun ScenarioContentFinishedPreview() {
    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                isLoading = false,
                title = "평생 한 가지 음식만 먹어야 한다면?",
                scripts = DummyData.dummyScripts,
                currentNodeId = "1",
                nodeEndTimeMs = 21_000L,
                currentPositionMs = 4_500L,
                maxListenedPositionMs = 21_000L,
                totalDurationMs = 21_000L,
                isFinished = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "종료 안내 다이얼로그", showBackground = true, showSystemUi = true)
@Composable
private fun ScenarioContentFinalVoteDialogPreview() {
    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                isLoading = false,
                title = "평생 한 가지 음식만 먹어야 한다면?",
                scripts = DummyData.dummyScripts,
                currentNodeId = "1",
                nodeEndTimeMs = 21_000L,
                currentPositionMs = 21_000L,
                maxListenedPositionMs = 21_000L,
                totalDurationMs = 21_000L,
                isFinished = true,
                isFinalVoteDialogVisible = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "오디오 오류", showBackground = true)
@Composable
private fun ScenarioContentAudioErrorPreview() {
    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(
                isLoading = false,
                title = "평생 한 가지 음식만 먹어야 한다면?",
                scripts = DummyData.dummyScripts,
                currentNodeId = "1",
                nodeEndTimeMs = 21_000L,
                isAudioErrorVisible = true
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

@Preview(name = "조회 실패", showBackground = true)
@Composable
private fun ScenarioContentLoadFailedPreview() {
    PickeTheme {
        ScenarioContent(
            uiState = ScenarioUiState(isLoading = false),
            onAction = {}
        )
    }
}