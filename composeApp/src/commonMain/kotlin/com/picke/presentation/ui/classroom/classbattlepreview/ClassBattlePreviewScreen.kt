package com.picke.presentation.ui.classroom.classbattlepreview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.picke.presentation.ui.classroom.classbattlepreview.component.ClassBattlePreviewBadge
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiAction
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiEvent
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiState
import com.picke.presentation.ui.component.AudioPlayerBar
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeChatSkeleton
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.scenario.component.ScenarioChatBubble
import com.picke.presentation.ui.scenario.model.ScenarioScriptUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val PREVIEW_TOTAL_DURATION_MS = 60_000L
private const val PREVIEW_POSITION_MS = 13_000L

private object ClassBattlePreviewScreenDimens {
    val speakerGroupSpacing = 14.dp
}

@Composable
fun ClassBattlePreviewScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    createAudioPlayer: () -> AudioPlayer = rememberAudioPlayerFactory(),
    viewModel: ClassBattlePreviewViewModel = koinViewModel(
        parameters = { parametersOf(createAudioPlayer()) }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassBattlePreviewUiEvent.NavigateBack -> onNavigateBack()

                ClassBattlePreviewUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onAction(ClassBattlePreviewUiAction.ScreenStop)
    }

    ClassBattlePreviewContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassBattlePreviewContent(
    uiState: ClassBattlePreviewUiState,
    onAction: (ClassBattlePreviewUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val title = uiState.title

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                modifier = Modifier.statusBarsPadding(),
                title = title?.let { PickeTopAppBarTitle.Center(it) },
                onBackClick = { onAction(ClassBattlePreviewUiAction.BackClick) }
            )
        },
        bottomBar = {
            AudioPlayerBar(
                isPlaying = uiState.isPlaying,
                currentPositionMs = uiState.currentPositionMs,
                totalDurationMs = uiState.totalDurationMs,
                playbackSpeed = uiState.playbackSpeed,
                isForwardEnabled = true,
                onPlayPauseClick = { onAction(ClassBattlePreviewUiAction.PlayPauseClick) },
                onSeek = { ratio -> onAction(ClassBattlePreviewUiAction.Seek(ratio)) },
                onRewindClick = { onAction(ClassBattlePreviewUiAction.RewindClick) },
                onForwardClick = { onAction(ClassBattlePreviewUiAction.ForwardClick) },
                onSpeedClick = { onAction(ClassBattlePreviewUiAction.SpeedClick) },
                onReplayClick = { onAction(ClassBattlePreviewUiAction.ReplayClick) }
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ClassBattlePreviewBadge(modifier = Modifier.padding(top = SpacingTokens.s8))

            when {
                uiState.isLoading -> PickeChatSkeleton(modifier = Modifier.weight(1f))

                title != null -> {
                    ClassBattlePreviewScriptSection(
                        scripts = uiState.visibleScripts,
                        activeIndex = uiState.activeIndex,
                        isPlaying = uiState.isPlaying,
                        onScriptClick = { startTimeMs ->
                            onAction(ClassBattlePreviewUiAction.ScriptClick(startTimeMs))
                        },
                        modifier = Modifier.weight(1f)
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
        }
    }
}

@Composable
private fun ClassBattlePreviewScriptSection(
    scripts: List<ScenarioScriptUiModel>,
    activeIndex: Int,
    isPlaying: Boolean,
    onScriptClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(activeIndex) {
        if (activeIndex in scripts.indices) listState.animateScrollToItem(activeIndex)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(
            start = SpacingTokens.s16,
            top = SpacingTokens.s20,
            end = SpacingTokens.s16,
            bottom = SpacingTokens.s40
        ),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
    ) {
        itemsIndexed(scripts) { index, script ->
            val showAvatarAndName =
                index == 0 || scripts[index - 1].speakerType != script.speakerType

            if (showAvatarAndName && index > 0) {
                Spacer(modifier = Modifier.height(ClassBattlePreviewScreenDimens.speakerGroupSpacing))
            }
            ScenarioChatBubble(
                script = script,
                isActive = isPlaying && index == activeIndex,
                showAvatarAndName = showAvatarAndName,
                onClick = { onScriptClick(script.startTimeMs) }
            )
        }
    }
}

@Preview(name = "재생 중", showBackground = true)
@Composable
private fun ClassBattlePreviewContentPreview() {
    PickeTheme {
        ClassBattlePreviewContent(
            uiState = ClassBattlePreviewUiState(
                isLoading = false,
                title = "인간은 본래 선한가, 악한가?",
                scripts = DummyData.dummyScripts,
                isPlaying = true,
                maxRevealedIndex = DummyData.dummyScripts.lastIndex,
                currentPositionMs = PREVIEW_POSITION_MS,
                totalDurationMs = PREVIEW_TOTAL_DURATION_MS
            ),
            onAction = {}
        )
    }
}

@Preview(name = "로딩", showBackground = true)
@Composable
private fun ClassBattlePreviewContentLoadingPreview() {
    PickeTheme {
        ClassBattlePreviewContent(
            uiState = ClassBattlePreviewUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun ClassBattlePreviewContentFailedPreview() {
    PickeTheme {
        ClassBattlePreviewContent(
            uiState = ClassBattlePreviewUiState(isLoading = false),
            onAction = {}
        )
    }
}