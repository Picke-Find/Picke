package com.picke.presentation.ui.scenario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.config.AppConfig
import com.picke.domain.feature.classroom.usecase.CompleteClassTtsUseCase
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassMidVoteUseCase
import com.picke.domain.feature.scenario.usecase.FetchBattleScenarioUseCase
import com.picke.presentation.audio.AudioPlayer
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.component.AudioPlayerDefaults.SKIP_INTERVAL_MS
import com.picke.presentation.ui.component.AudioPlayerDefaults.SYNC_INTERVAL_MS
import com.picke.presentation.ui.scenario.model.ScenarioMutation
import com.picke.presentation.ui.scenario.model.ScenarioNodeUiModel
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioUiAction
import com.picke.presentation.ui.scenario.model.ScenarioUiEvent
import com.picke.presentation.ui.scenario.model.ScenarioUiModel
import com.picke.presentation.ui.scenario.model.ScenarioUiState
import com.picke.presentation.ui.scenario.model.toUiModel
import com.picke.presentation.util.ScenarioAudioKey
import com.picke.presentation.util.splitScriptsBySentence
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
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

class ScenarioViewModel(
    private val audioPlayer: AudioPlayer,
    savedStateHandle: SavedStateHandle,
    private val fetchBattleScenarioUseCase: FetchBattleScenarioUseCase,
    private val getClassBattleUseCase: GetClassBattleUseCase,
    private val submitClassMidVoteUseCase: SubmitClassMidVoteUseCase,
    private val completeClassTtsUseCase: CompleteClassTtsUseCase
) : ViewModel() {

    private val route = savedStateHandle.toRoute<AppRoute.Scenario>()
    private val battleId: Long = route.battleId
    private val classId: Long? = route.classId

    private val _uiState = MutableStateFlow(ScenarioUiState(isClassBattle = classId != null))
    val uiState: StateFlow<ScenarioUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ScenarioUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ScenarioUiEvent> = _uiEvent.receiveAsFlow()

    private var scenario: ScenarioUiModel? = null
    private var currentAudioKey: String? = null
    private var syncJob: Job? = null
    private var endHandledNodeId: String? = null

    init {
        audioPlayer.onPlaybackEnded = { handleNodeEnd() }
        observePlayingState()
        observePlaybackError()
        fetchScenario()
    }

    fun onAction(action: ScenarioUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ScenarioUiState, action: ScenarioUiAction) {
        when (action) {
            is ScenarioUiAction.StateOnly -> Unit

            ScenarioUiAction.BackClick -> sendEvent(ScenarioUiEvent.NavigateBack)

            is ScenarioUiAction.ScriptClick -> seekWithinListened(state, action.startTimeMs)

            is ScenarioUiAction.OptionConfirm -> selectOption(state, action.option)

            ScenarioUiAction.FinalVoteClick -> moveToFinalVote(state)

            is ScenarioUiAction.Seek -> {
                val seekPositionMs = (state.totalDurationMs * action.ratio).toLong()
                seekWithinListened(state, seekPositionMs)
            }

            ScenarioUiAction.SpeedClick -> audioPlayer.setPlaybackSpeed(state.nextPlaybackSpeed)

            ScenarioUiAction.RewindClick -> {
                val rewindPositionMs = audioPlayer.currentPosition - SKIP_INTERVAL_MS
                seekAndPlay(maxOf(0L, rewindPositionMs))
            }

            ScenarioUiAction.PlayPauseClick -> togglePlayPause()

            ScenarioUiAction.ForwardClick -> seekForward(state)

            ScenarioUiAction.ReplayClick -> seekAndPlay(0L)

            ScenarioUiAction.ReviewConfirm -> seekAndPlay(0L)

            ScenarioUiAction.FinalVoteConfirm -> moveToFinalVote(state)

            ScenarioUiAction.ScreenStop -> audioPlayer.pause()
        }
    }

    private fun sendEvent(event: ScenarioUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observePlayingState() {
        viewModelScope.launch {
            audioPlayer.isPlaying.collect { isPlaying ->
                _uiState.update { reduce(it, ScenarioMutation.PlayingChanged(isPlaying)) }
                if (isPlaying) startSync() else stopSync()
            }
        }
    }

    private fun observePlaybackError() {
        viewModelScope.launch {
            audioPlayer.hasPlaybackError.collect { hasError ->
                _uiState.update { reduce(it, ScenarioMutation.PlaybackErrorChanged(hasError)) }
            }
        }
    }

    private fun fetchScenario() {
        viewModelScope.launch {
            val isMidVoteEnabledDeferred = async { loadIsMidVoteEnabled() }
            val scenarioDeferred = async { fetchBattleScenarioUseCase(battleId.toString()) }
            val isMidVoteEnabled = isMidVoteEnabledDeferred.await().getOrNull()
            val board = scenarioDeferred.await().getOrNull()

            if (isMidVoteEnabled == null || board == null) {
                _uiState.update { reduce(it, ScenarioMutation.ScenarioLoadFailed) }
                sendEvent(ScenarioUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val loadedScenario = board.toUiModel()
            scenario = loadedScenario
            val mutation = ScenarioMutation.ScenarioLoaded(
                title = board.title,
                isMidVoteEnabled = isMidVoteEnabled
            )
            _uiState.update { reduce(it, mutation) }
            startNode(loadedScenario.startNodeId)
        }
    }

    private suspend fun loadIsMidVoteEnabled(): Result<Boolean> =
        if (classId == null) {
            Result.success(false)
        } else {
            getClassBattleUseCase(classId).map { classBattle -> classBattle.midVoteEnabled }
        }

    private fun seekWithinListened(state: ScenarioUiState, positionMs: Long) {
        seekAndPlay(minOf(positionMs, state.nodeEndTimeMs, state.maxListenedPositionMs))
    }

    private fun selectOption(state: ScenarioUiState, option: ScenarioOptionUiModel) {
        if (!state.isOptionConfirmEnabled) return

        if (classId != null && state.isMidVoteEnabled) {
            submitMidVote(classId, state.currentNodeId, option)
        } else {
            startNode(option.nextNodeId)
        }
    }

    private fun submitMidVote(
        classId: Long,
        nodeId: String,
        option: ScenarioOptionUiModel
    ) {
        val checkpointId = nodeId.toLongOrNull()
        if (checkpointId == null) {
            _uiState.update { reduce(it, ScenarioMutation.RequestFailed) }
            sendEvent(ScenarioUiEvent.ShowActionFailedToast)
            return
        }

        viewModelScope.launch {
            submitClassMidVoteUseCase(
                classId = classId,
                checkpointId = checkpointId,
                optionId = option.optionId
            ).onSuccess {
                _uiState.update { reduce(it, ScenarioMutation.MidVoteSubmitted(option)) }
                startNode(option.nextNodeId)
            }.onFailure {
                _uiState.update { reduce(it, ScenarioMutation.RequestFailed) }
                sendEvent(ScenarioUiEvent.ShowActionFailedToast)
            }
        }
    }

    private fun moveToFinalVote(state: ScenarioUiState) {
        if (state.isRequesting) return

        if (classId == null) {
            sendEvent(ScenarioUiEvent.NavigateToNextStep(battleId))
        } else {
            completeClassTts(classId)
        }
    }

    private fun completeClassTts(classId: Long) {
        viewModelScope.launch {
            completeClassTtsUseCase(classId)
                .onSuccess { sendEvent(ScenarioUiEvent.NavigateToClassPostVote(classId)) }
                .onFailure {
                    _uiState.update { reduce(it, ScenarioMutation.RequestFailed) }
                    sendEvent(ScenarioUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun togglePlayPause() {
        if (audioPlayer.isPlaying.value) audioPlayer.pause() else audioPlayer.play()
    }

    private fun seekForward(state: ScenarioUiState) {
        if (!state.isForwardEnabled) return

        seekAndPlay(minOf(audioPlayer.currentPosition + SKIP_INTERVAL_MS, state.nodeEndTimeMs))
    }

    private fun startNode(nodeId: String) {
        val currentScenario = scenario ?: return
        val node = currentScenario.nodes[nodeId] ?: return

        loadNodeAudio(currentScenario, node)

        val sortedScripts = node.scripts.sortedBy { it.startTimeMs }
        val startMs = sortedScripts.firstOrNull()?.startTimeMs ?: _uiState.value.currentPositionMs
        val endMs = startMs + node.audioDuration.seconds.inWholeMilliseconds

        _uiState.update {
            reduce(
                it,
                ScenarioMutation.NodeStarted(
                    nodeId = nodeId,
                    scripts = splitScriptsBySentence(sortedScripts, endMs),
                    nodeEndTimeMs = endMs
                )
            )
        }
        audioPlayer.play()
    }

    private fun loadNodeAudio(currentScenario: ScenarioUiModel, node: ScenarioNodeUiModel) {
        val targetKey = when {
            node.nodeName.contains(ScenarioAudioKey.NODE_SUFFIX_A) -> ScenarioAudioKey.PATH_A

            node.nodeName.contains(ScenarioAudioKey.NODE_SUFFIX_B) -> ScenarioAudioKey.PATH_B

            else -> currentAudioKey ?: currentScenario.audios.keys.firstOrNull()
        }
        if (targetKey == null || targetKey == currentAudioKey) return

        val audioUrl = currentScenario.audios[targetKey] ?: return
        val fullAudioUrl = if (audioUrl.startsWith("http")) {
            audioUrl
        } else {
            "${AppConfig.API_BASE_URL}${audioUrl.removePrefix("/")}"
        }

        currentAudioKey = targetKey
        audioPlayer.loadAudio(fullAudioUrl, _uiState.value.currentPositionMs)
    }

    private fun handleNodeEnd() {
        audioPlayer.pause()

        val node = scenario?.nodes?.get(_uiState.value.currentNodeId) ?: return
        if (endHandledNodeId == node.nodeId) return

        val nextNodeId = node.autoNextNodeId

        endHandledNodeId = node.nodeId
        if (nextNodeId != null) {
            startNode(nextNodeId)
        } else if (node.interactiveOptions.isNotEmpty()) {
            _uiState.update { reduce(it, ScenarioMutation.OptionsShown(node.interactiveOptions)) }
        } else {
            _uiState.update { reduce(it, ScenarioMutation.ScenarioFinished) }
        }
    }

    private fun startSync() {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            while (isActive) {
                syncPlayback(audioPlayer.currentPosition)
                delay(SYNC_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun stopSync() {
        syncJob?.cancel()
        syncJob = null
    }

    private fun syncPlayback(positionMs: Long) {
        _uiState.update {
            reduce(it, ScenarioMutation.PlaybackSynced(positionMs, audioPlayer.duration))
        }
        if (_uiState.value.isNodeEnded && audioPlayer.isPlaying.value) handleNodeEnd()
    }

    private fun seekAndPlay(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
        syncPlayback(positionMs)
        audioPlayer.play()
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}