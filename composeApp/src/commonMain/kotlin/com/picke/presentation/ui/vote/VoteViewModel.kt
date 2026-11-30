package com.picke.presentation.ui.vote

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.battle.usecase.GetBattleDetailUseCase
import com.picke.domain.feature.share.usecase.GetBattleShareLinkUseCase
import com.picke.domain.feature.vote.usecase.SubmitVoteResult
import com.picke.domain.feature.vote.usecase.SubmitVoteUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.vote.model.InstagramStoryBackground
import com.picke.presentation.ui.vote.model.KakaoShareContent
import com.picke.presentation.ui.vote.model.VoteMutation
import com.picke.presentation.ui.vote.model.VoteType
import com.picke.presentation.ui.vote.model.VoteUiAction
import com.picke.presentation.ui.vote.model.VoteUiEvent
import com.picke.presentation.ui.vote.model.VoteUiState
import com.picke.presentation.ui.vote.model.toUiModel
import com.picke.resources.Res
import com.picke.resources.share_kakao_battle_button
import com.picke.resources.share_kakao_battle_title
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class VoteViewModel(
    voteType: VoteType,
    private val battleSharer: BattleSharer,
    savedStateHandle: SavedStateHandle,
    private val getBattleDetailUseCase: GetBattleDetailUseCase,
    private val submitVoteUseCase: SubmitVoteUseCase,
    private val getBattleShareLinkUseCase: GetBattleShareLinkUseCase
) : ViewModel() {

    private val battleId: Long = checkNotNull(savedStateHandle.get<Long>(AppRoute.ARG_BATTLE_ID))

    private val _uiState =
        MutableStateFlow(VoteUiState(voteType = voteType, shareChannels = battleSharer.channels))
    val uiState: StateFlow<VoteUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<VoteUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<VoteUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchBattleDetail()
    }

    fun onAction(action: VoteUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: VoteUiState, action: VoteUiAction) {
        when (action) {
            is VoteUiAction.StateOnly -> Unit

            VoteUiAction.BackClick -> sendEvent(VoteUiEvent.NavigateBack)

            VoteUiAction.ShareClick -> fetchShareLink(state)

            VoteUiAction.SubmitClick -> submitVote(state)

            is VoteUiAction.ShareChannelClick -> shareBattle(state, action.channel)

            is VoteUiAction.InstagramCaptureReceive -> {
                shareBattle(state, ShareChannel.INSTAGRAM, action.image)
            }
        }
    }

    private fun sendEvent(event: VoteUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchBattleDetail() {
        viewModelScope.launch {
            getBattleDetailUseCase(battleId)
                .onSuccess { battleDetail ->
                    _uiState.update {
                        reduce(it, VoteMutation.BattleDetailLoaded(battleDetail.toUiModel()))
                    }
                }
                .onFailure {
                    _uiState.update { reduce(it, VoteMutation.BattleDetailLoadFailed) }
                    sendEvent(VoteUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun fetchShareLink(state: VoteUiState) {
        if (!state.isShareLinkFetchNeeded) return

        viewModelScope.launch {
            getBattleShareLinkUseCase(battleId.toInt())
                .onSuccess { shareLink ->
                    val kakaoShareContent = createKakaoShareContent(state, shareLink.shareUrl)
                    _uiState.update {
                        reduce(
                            it,
                            VoteMutation.ShareLinkLoaded(shareLink.shareUrl, kakaoShareContent)
                        )
                    }
                }
                .onFailure {
                    _uiState.update { reduce(it, VoteMutation.RequestFailed) }
                }
        }
    }

    private fun submitVote(state: VoteUiState) {
        if (!state.isSubmitEnabled) return

        val optionId = state.selectedOptionId ?: return

        viewModelScope.launch {
            submitVoteUseCase(
                battleId = battleId,
                optionId = optionId,
                isPreVote = state.voteType == VoteType.PRE
            ).onSuccess { result ->
                when (result) {
                    SubmitVoteResult.Success -> {
                        sendEvent(VoteUiEvent.NavigateToNextStep(battleId))
                    }

                    SubmitVoteResult.InsufficientPoints -> {
                        _uiState.update { reduce(it, VoteMutation.PointShortage) }
                    }
                }
            }.onFailure {
                _uiState.update { reduce(it, VoteMutation.RequestFailed) }
                sendEvent(VoteUiEvent.ShowActionFailedToast)
            }
        }
    }

    private fun shareBattle(
        state: VoteUiState,
        channel: ShareChannel,
        capturedImage: ImageBitmap? = null
    ) {
        if (channel == ShareChannel.INSTAGRAM && capturedImage == null) return

        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val isShared = shareToChannel(state, channel, capturedImage)
            if (isShared) completeShare(channel) else sendEvent(VoteUiEvent.ShowActionFailedToast)
        }
    }

    private suspend fun shareToChannel(
        state: VoteUiState,
        channel: ShareChannel,
        capturedImage: ImageBitmap?
    ): Boolean {
        val shareUrl = state.shareUrl
        val kakaoShareContent = state.kakaoShareContent

        return when (channel) {
            ShareChannel.KAKAO -> {
                kakaoShareContent != null && battleSharer.shareToKakao(kakaoShareContent)
            }

            ShareChannel.INSTAGRAM -> {
                capturedImage != null && battleSharer.shareToInstagramStory(
                    image = capturedImage,
                    background = state.voteType.storyBackground()
                )
            }

            ShareChannel.LINK -> {
                shareUrl != null && battleSharer.copyLink(shareUrl)
            }
        }
    }

    private fun completeShare(channel: ShareChannel) {
        when (channel) {
            ShareChannel.KAKAO, ShareChannel.INSTAGRAM -> Unit

            ShareChannel.LINK -> sendEvent(VoteUiEvent.ShowLinkCopiedToast)
        }
    }

    private suspend fun createKakaoShareContent(
        state: VoteUiState,
        shareUrl: String
    ): KakaoShareContent? {
        val battleDetail = state.battleDetail ?: return null
        val imageUrl = battleDetail.thumbnailUrl ?: return null
        val description =
            if (state.voteType == VoteType.PRE) battleDetail.summary else battleDetail.description

        return KakaoShareContent(
            title = getString(Res.string.share_kakao_battle_title, battleDetail.title),
            description = description,
            imageUrl = imageUrl,
            linkUrl = shareUrl,
            buttonTitle = getString(Res.string.share_kakao_battle_button)
        )
    }

    private fun VoteType.storyBackground(): InstagramStoryBackground = when (this) {
        VoteType.PRE -> InstagramStoryBackground.LIGHT

        VoteType.POST -> InstagramStoryBackground.DARK
    }
}