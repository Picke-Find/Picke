package com.picke.presentation.ui.scenario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.config.AppConfig
import com.picke.presentation.audio.AudioPlayer
import com.picke.presentation.ui.component.AudioPlayerDefaults.PLAYBACK_SPEEDS
import com.picke.presentation.ui.component.AudioPlayerDefaults.SKIP_INTERVAL_MS
import com.picke.presentation.ui.component.AudioPlayerDefaults.SYNC_INTERVAL_MS
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioUiModel
import com.picke.presentation.ui.scenario.model.ScenarioUiState
import com.picke.presentation.ui.scenario.model.toUiModel
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.ScenarioAudioKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val TEST_LOAD_DELAY_MS = 1_500L

class ScenarioViewModel(
    private val audioPlayer: AudioPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScenarioUiState())
    val uiState: StateFlow<ScenarioUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var fullScenario: ScenarioUiModel? = null
    private var currentAudioKey: String? = null

    init {
        audioPlayer.onPlaybackEnded = { handleNodeEnd() }
        observePlayingState()
        observePlaybackError()
    }

    private fun observePlayingState() {
        viewModelScope.launch {
            audioPlayer.isPlaying.collect { isPlaying ->
                _uiState.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startSync() else stopSync()
            }
        }
    }

    private fun observePlaybackError() {
        viewModelScope.launch {
            audioPlayer.hasPlaybackError.collect { hasError ->
                _uiState.update { it.copy(showAudioError = hasError) }
            }
        }
    }

    fun loadScenario() {
        if (_uiState.value.isLoading || fullScenario != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, maxListenedPositionMs = 0L) }
            delay(TEST_LOAD_DELAY_MS.milliseconds)
            val scenario = DummyData.dummyScenarioBoard.toUiModel()
            fullScenario = scenario
            _uiState.update { it.copy(isLoading = false) }
            loadNode(scenario.startNodeId)
        }
    }

    fun togglePlayPause() {
        if (audioPlayer.isPlaying.value) pauseAudio() else playAudio()
    }

    fun onScreenStopped() {
        pauseAudio()
    }

    fun seekRewind() {
        seekAndPlay(maxOf(0L, audioPlayer.currentPosition - SKIP_INTERVAL_MS))
    }

    fun seekToPosition(ratio: Float) {
        val newPos = (_uiState.value.totalDurationMs * ratio).toLong()
        val safePos =
            minOf(newPos, _uiState.value.nodeEndTimeMs, _uiState.value.maxListenedPositionMs)
        seekAndPlay(safePos)
    }

    fun seekForward() {
        if (!_uiState.value.isForwardEnabled) return
        val safePos = minOf(
            audioPlayer.currentPosition + SKIP_INTERVAL_MS,
            _uiState.value.nodeEndTimeMs
        )
        seekAndPlay(safePos)
    }

    fun cyclePlaybackSpeed() {
        val nextIndex =
            (PLAYBACK_SPEEDS.indexOf(_uiState.value.playbackSpeed) + 1).mod(PLAYBACK_SPEEDS.size)
        val nextSpeed = PLAYBACK_SPEEDS[nextIndex]
        _uiState.update { it.copy(playbackSpeed = nextSpeed) }
        audioPlayer.setPlaybackSpeed(nextSpeed)
    }

    fun replayFromStart() {
        seekAndPlay(0)
    }

    fun selectOption(option: ScenarioOptionUiModel) {
        loadNode(option.nextNodeId)
    }

    private fun loadNode(nodeId: String) {
        val node = fullScenario?.nodes?.get(nodeId) ?: return

        val targetKey = when {
            node.nodeName.contains(ScenarioAudioKey.NODE_SUFFIX_A) -> ScenarioAudioKey.PATH_A
            node.nodeName.contains(ScenarioAudioKey.NODE_SUFFIX_B) -> ScenarioAudioKey.PATH_B
            else -> currentAudioKey ?: fullScenario?.audios?.keys?.firstOrNull()
        }

        if (targetKey != null && targetKey != currentAudioKey) {
            val audioUrl = fullScenario?.audios?.get(targetKey)
            if (audioUrl != null) {
                currentAudioKey = targetKey
                val fullAudioUrl =
                    if (audioUrl.startsWith("http")) audioUrl
                    else "${AppConfig.API_BASE_URL}${audioUrl.removePrefix("/")}"
                audioPlayer.loadAudio(fullAudioUrl, _uiState.value.currentPositionMs)
            }
        }

        val sortedScripts = node.scripts.sortedBy { it.startTimeMs }
        val startMs = sortedScripts.firstOrNull()?.startTimeMs ?: _uiState.value.currentPositionMs
        val endMs = startMs + (node.audioDuration * 1000L)

        _uiState.update {
            it.copy(
                nodeEndTimeMs = endMs,
                interactiveOptions = emptyList(),
                currentNodeId = nodeId,
                showOptions = false
            )
        }

        playAudio()
    }

    private fun updateSync(positionMs: Long) {
        val newMaxListened = maxOf(_uiState.value.maxListenedPositionMs, positionMs)
        val isNodeEnded = positionMs >= _uiState.value.nodeEndTimeMs

        _uiState.update {
            it.copy(
                currentPositionMs = positionMs,
                maxListenedPositionMs = newMaxListened,
                totalDurationMs = audioPlayer.duration,
                showOptions = isNodeEnded
            )
        }

        if (isNodeEnded && audioPlayer.isPlaying.value) {
            handleNodeEnd()
        }
    }

    private fun handleNodeEnd() {
        pauseAudio()
        val currentNode = fullScenario?.nodes?.get(_uiState.value.currentNodeId) ?: return

        if (currentNode.autoNextNodeId != null) {
            loadNode(currentNode.autoNextNodeId)
        } else if (currentNode.interactiveOptions.isNotEmpty()) {
            _uiState.update { it.copy(interactiveOptions = currentNode.interactiveOptions) }
        } else {
            _uiState.update { it.copy(showFinalVoteDialog = true) }
        }
    }

    private fun playAudio() {
        audioPlayer.play()
    }

    private fun pauseAudio() {
        audioPlayer.pause()
    }

    private fun startSync() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                updateSync(audioPlayer.currentPosition)
                delay(SYNC_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun stopSync() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun seekAndPlay(positionMs: Long) {
        _uiState.update { it.copy(showFinalVoteDialog = false) }
        audioPlayer.seekTo(positionMs)
        updateSync(positionMs)
        playAudio()
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}