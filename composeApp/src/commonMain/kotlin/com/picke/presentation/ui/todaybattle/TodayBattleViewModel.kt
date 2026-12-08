package com.picke.presentation.ui.todaybattle

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.battle.usecase.GetBattleStatusUseCase
import com.picke.domain.feature.share.usecase.GetBattleShareLinkUseCase
import com.picke.domain.feature.todaybattle.usecase.FetchTodayBattlesUseCase
import com.picke.domain.feature.vote.usecase.SubmitVoteResult
import com.picke.domain.feature.vote.usecase.SubmitVoteUseCase
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.share.InstagramStoryBackground
import com.picke.presentation.share.ShareResult
import com.picke.presentation.share.ShareUiState
import com.picke.presentation.share.createBattleKakaoShareContent
import com.picke.presentation.share.share
import com.picke.presentation.ui.battleentry.model.BattleStep
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.todaybattle.model.TodayBattleMutation
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiAction
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiEvent
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiState
import com.picke.presentation.ui.todaybattle.model.toUiModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TodayBattleViewModel(
    private val contentSharer: ContentSharer,
    private val fetchTodayBattlesUseCase: FetchTodayBattlesUseCase,
    private val getBattleStatusUseCase: GetBattleStatusUseCase,
    private val submitVoteUseCase: SubmitVoteUseCase,
    private val getBattleShareLinkUseCase: GetBattleShareLinkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TodayBattleUiState(share = ShareUiState(channels = contentSharer.channels))
    )
    val uiState: StateFlow<TodayBattleUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<TodayBattleUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<TodayBattleUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchTodayBattles()
    }

    fun onAction(action: TodayBattleUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: TodayBattleUiState, action: TodayBattleUiAction) {
        when (action) {
            is TodayBattleUiAction.StateOnly -> Unit

            TodayBattleUiAction.BackClick -> sendEvent(TodayBattleUiEvent.NavigateBack)

            TodayBattleUiAction.ShareClick -> fetchShareLink(state)

            TodayBattleUiAction.EnterClick -> enterBattle(state)

            is TodayBattleUiAction.ShareChannelClick -> shareBattle(state, action.channel)

            is TodayBattleUiAction.InstagramCaptureReceive -> {
                shareBattle(state, ShareChannel.INSTAGRAM, action.image)
            }
        }
    }

    private fun sendEvent(event: TodayBattleUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchTodayBattles() {
        viewModelScope.launch {
            fetchTodayBattlesUseCase()
                .onSuccess { todayBattle ->
                    val todayBattleUiModels = todayBattle.items.map { it.toUiModel() }
                    val mutation = TodayBattleMutation.TodayBattlesLoaded(todayBattleUiModels)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, TodayBattleMutation.TodayBattlesLoadFailed) }
                    sendEvent(TodayBattleUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun fetchShareLink(state: TodayBattleUiState) {
        if (!state.isShareLinkFetchNeeded) return

        val todayBattle = state.todayBattles?.firstOrNull()
        if (todayBattle == null) {
            _uiState.update { reduce(it, TodayBattleMutation.RequestFailed) }
            return
        }

        viewModelScope.launch {
            getBattleShareLinkUseCase(todayBattle.battleId.toInt())
                .onSuccess { shareLink ->
                    val kakaoShareContent = createBattleKakaoShareContent(
                        title = todayBattle.title,
                        description = todayBattle.summary,
                        thumbnailUrl = todayBattle.thumbnailUrl,
                        shareUrl = shareLink.shareUrl
                    )
                    val mutation =
                        TodayBattleMutation.ShareLinkLoaded(shareLink.shareUrl, kakaoShareContent)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, TodayBattleMutation.RequestFailed) }
                }
        }
    }

    private fun enterBattle(state: TodayBattleUiState) {
        if (!state.isEnterEnabled) return

        val battleId = state.todayBattles?.firstOrNull()?.battleId
        val optionId = state.selectedOptionId
        if (battleId == null || optionId == null) {
            failRequest()
            return
        }

        viewModelScope.launch {
            getBattleStatusUseCase(battleId)
                .onSuccess { battleStatus ->
                    if (BattleStep.from(battleStatus.step) == BattleStep.NONE) {
                        submitPreVote(battleId, optionId)
                    } else {
                        sendEvent(TodayBattleUiEvent.NavigateToBattle(battleId))
                    }
                }
                .onFailure { failRequest() }
        }
    }

    private suspend fun submitPreVote(battleId: Long, optionId: Long) {
        submitVoteUseCase(
            battleId = battleId,
            optionId = optionId,
            isPreVote = true
        ).onSuccess { result ->
            when (result) {
                SubmitVoteResult.Success -> sendEvent(TodayBattleUiEvent.NavigateToScenario(battleId))

                SubmitVoteResult.InsufficientPoints -> failRequest()
            }
        }.onFailure { failRequest() }
    }

    private fun failRequest() {
        _uiState.update { reduce(it, TodayBattleMutation.RequestFailed) }
        sendEvent(TodayBattleUiEvent.ShowActionFailedToast)
    }

    private fun shareBattle(
        state: TodayBattleUiState,
        channel: ShareChannel,
        capturedImage: ImageBitmap? = null
    ) {
        if (channel == ShareChannel.INSTAGRAM && capturedImage == null) return

        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val shareResult = contentSharer.share(
                channel = channel,
                shareUrl = state.share.shareUrl,
                kakaoShareContent = state.share.kakaoShareContent,
                instagramImage = capturedImage,
                instagramBackground = InstagramStoryBackground.DARK
            )
            when (shareResult) {
                ShareResult.SHARED -> Unit

                ShareResult.LINK_COPIED -> sendEvent(TodayBattleUiEvent.ShowLinkCopiedToast)

                ShareResult.FAILED -> sendEvent(TodayBattleUiEvent.ShowActionFailedToast)
            }
        }
    }
}