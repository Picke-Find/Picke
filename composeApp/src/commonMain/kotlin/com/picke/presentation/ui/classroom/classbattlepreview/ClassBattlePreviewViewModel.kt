package com.picke.presentation.ui.classroom.classbattlepreview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.config.AppConfig
import com.picke.domain.feature.scenario.model.ScenarioBoard
import com.picke.domain.feature.scenario.usecase.ScenarioUseCases
import com.picke.presentation.audio.AudioPlayer
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewMutation
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiAction
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiEvent
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiState
import com.picke.presentation.ui.component.AudioPlayerDefaults.SKIP_INTERVAL_MS
import com.picke.presentation.ui.component.AudioPlayerDefaults.SYNC_INTERVAL_MS
import com.picke.presentation.ui.scenario.model.toUiModel
import com.picke.presentation.util.splitScriptsBySentence
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val PREVIEW_DURATION_MS = 60_000L

class ClassBattlePreviewViewModel(
    savedStateHandle: SavedStateHandle,
    private val audioPlayer: AudioPlayer,
    private val scenarioUseCases: ScenarioUseCases
) : ViewModel() {

    private val battleId: Long = savedStateHandle.toRoute<AppRoute.ClassBattlePreview>().battleId

    private val _uiState = MutableStateFlow(ClassBattlePreviewUiState())
    val uiState: StateFlow<ClassBattlePreviewUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassBattlePreviewUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassBattlePreviewUiEvent> = _uiEvent.receiveAsFlow()

    private var syncJob: Job? = null

    init {
        observePlayingState()
        fetchBattlePreview()
    }

    fun onAction(action: ClassBattlePreviewUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(
        state: ClassBattlePreviewUiState,
        action: ClassBattlePreviewUiAction
    ) {
        when (action) {
            ClassBattlePreviewUiAction.BackClick -> sendEvent(ClassBattlePreviewUiEvent.NavigateBack)

            is ClassBattlePreviewUiAction.ScriptClick -> seekAndPlay(action.startTimeMs)

            is ClassBattlePreviewUiAction.Seek -> seekToRatio(state, action.ratio)

            ClassBattlePreviewUiAction.SpeedClick -> audioPlayer.setPlaybackSpeed(state.nextPlaybackSpeed)

            ClassBattlePreviewUiAction.RewindClick -> seekBy(-SKIP_INTERVAL_MS)

            ClassBattlePreviewUiAction.PlayPauseClick -> togglePlayPause(state)

            ClassBattlePreviewUiAction.ForwardClick -> seekBy(SKIP_INTERVAL_MS)

            ClassBattlePreviewUiAction.ReplayClick -> seekAndPlay(0L)

            ClassBattlePreviewUiAction.ScreenStop -> audioPlayer.pause()
        }
    }

    private fun sendEvent(event: ClassBattlePreviewUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observePlayingState() {
        viewModelScope.launch {
            audioPlayer.isPlaying.collect { isPlaying ->
                val mutation = ClassBattlePreviewMutation.PlayingChanged(isPlaying)
                _uiState.update { reduce(it, mutation) }
                if (isPlaying) startSync() else stopSync()
            }
        }
    }

    private fun fetchBattlePreview() {
        viewModelScope.launch {
            scenarioUseCases.fetchBattleScenarioUseCase(battleId.toString())
                .onSuccess { board -> startPreview(board) }
                .onFailure { failLoad() }
        }
    }

    private fun startPreview(board: ScenarioBoard) {
        val scenario = board.toUiModel()
        val startNode = scenario.nodes[scenario.startNodeId]
        val audioUrl = scenario.audios.values.firstOrNull()

        if (startNode == null || audioUrl == null) {
            failLoad()
            return
        }

        val sortedScripts = startNode.scripts.sortedBy { it.startTimeMs }
        val startMs = sortedScripts.firstOrNull()?.startTimeMs ?: 0L
        val endMs = startMs + startNode.audioDuration.seconds.inWholeMilliseconds
        val previewScripts = splitScriptsBySentence(sortedScripts, endMs)
            .filter { it.startTimeMs < PREVIEW_DURATION_MS }
        val mutation = ClassBattlePreviewMutation.BattlePreviewLoaded(
            title = board.title,
            scripts = previewScripts,
            totalDurationMs = PREVIEW_DURATION_MS
        )
        val fullAudioUrl = if (audioUrl.startsWith("http")) {
            audioUrl
        } else {
            "${AppConfig.API_BASE_URL}${audioUrl.removePrefix("/")}"
        }

        _uiState.update { reduce(it, mutation) }
        audioPlayer.loadAudio(fullAudioUrl)
        audioPlayer.play()
    }

    private fun failLoad() {
        _uiState.update { reduce(it, ClassBattlePreviewMutation.BattlePreviewLoadFailed) }
        sendEvent(ClassBattlePreviewUiEvent.ShowLoadFailedToast)
    }

    private fun seekToRatio(state: ClassBattlePreviewUiState, ratio: Float) {
        val positionMs = (state.totalDurationMs * ratio).toLong()
        seekAndPlay(positionMs)
    }

    private fun seekBy(offsetMs: Long) {
        val positionMs = audioPlayer.currentPosition + offsetMs
        seekAndPlay(positionMs)
    }

    private fun togglePlayPause(state: ClassBattlePreviewUiState) {
        when {
            state.isPreviewEnded -> Unit
            state.isPlaying -> audioPlayer.pause()
            else -> audioPlayer.play()
        }
    }

    private fun seekAndPlay(positionMs: Long) {
        val targetMs = positionMs.coerceIn(0L, PREVIEW_DURATION_MS)
        audioPlayer.seekTo(targetMs)
        syncPosition(targetMs)
        if (!_uiState.value.isPreviewEnded) audioPlayer.play()
    }

    private fun startSync() {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            while (isActive) {
                syncPosition(audioPlayer.currentPosition)
                delay(SYNC_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun stopSync() {
        syncJob?.cancel()
        syncJob = null
    }

    private fun syncPosition(positionMs: Long) {
        val previewPositionMs = minOf(positionMs, PREVIEW_DURATION_MS)
        _uiState.update { reduce(it, ClassBattlePreviewMutation.PositionSynced(previewPositionMs)) }
        if (_uiState.value.isPreviewEnded) audioPlayer.pause()
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}