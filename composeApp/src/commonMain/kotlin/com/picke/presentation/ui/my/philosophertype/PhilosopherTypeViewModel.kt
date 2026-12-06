package com.picke.presentation.ui.my.philosophertype

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.config.AppConfig
import com.picke.domain.feature.mypage.usecase.GetPhilosopherTypeUseCase
import com.picke.domain.feature.share.usecase.GetPhilosopherTypeShareKeyUseCase
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.share.InstagramStoryBackground
import com.picke.presentation.share.KakaoShareContent
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeLoadState
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeMutation
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiAction
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiEvent
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiState
import com.picke.presentation.ui.my.philosophertype.model.toUiModel
import com.picke.resources.Res
import com.picke.resources.share_kakao_philosopher_type_button
import com.picke.resources.share_kakao_philosopher_type_title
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

private const val PHILOSOPHER_TYPE_SHARE_PATH = "recap/"

class PhilosopherTypeViewModel(
    private val contentSharer: ContentSharer,
    private val getPhilosopherTypeUseCase: GetPhilosopherTypeUseCase,
    private val getPhilosopherTypeShareKeyUseCase: GetPhilosopherTypeShareKeyUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(PhilosopherTypeUiState(shareChannels = contentSharer.channels))
    val uiState: StateFlow<PhilosopherTypeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PhilosopherTypeUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PhilosopherTypeUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchPhilosopherType()
    }

    fun onAction(action: PhilosopherTypeUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PhilosopherTypeUiState, action: PhilosopherTypeUiAction) {
        when (action) {
            is PhilosopherTypeUiAction.StateOnly -> Unit

            PhilosopherTypeUiAction.BackClick -> sendEvent(PhilosopherTypeUiEvent.NavigateBack)

            is PhilosopherTypeUiAction.ShareChannelClick -> {
                sharePhilosopherType(state, action.channel)
            }

            is PhilosopherTypeUiAction.ShareCaptureReceive -> fetchShareContent(state, action.image)
        }
    }

    private fun sendEvent(event: PhilosopherTypeUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchPhilosopherType() {
        viewModelScope.launch {
            getPhilosopherTypeUseCase()
                .onSuccess { philosopherType ->
                    val mutation =
                        PhilosopherTypeMutation.PhilosopherTypeLoaded(philosopherType?.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    val mutation = PhilosopherTypeMutation.PhilosopherTypeLoadFailed
                    _uiState.update { reduce(it, mutation) }
                    sendEvent(PhilosopherTypeUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun fetchShareContent(state: PhilosopherTypeUiState, image: ImageBitmap) {
        viewModelScope.launch {
            getPhilosopherTypeShareKeyUseCase()
                .onSuccess { shareKey ->
                    val shareUrl =
                        "${AppConfig.API_BASE_URL}$PHILOSOPHER_TYPE_SHARE_PATH${shareKey.shareKey}"
                    val kakaoShareContent = createKakaoShareContent(state, image, shareUrl)
                    val mutation =
                        PhilosopherTypeMutation.ShareContentLoaded(shareUrl, kakaoShareContent)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, PhilosopherTypeMutation.RequestFailed) }
                }
        }
    }

    private fun sharePhilosopherType(state: PhilosopherTypeUiState, channel: ShareChannel) {
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val isShared = shareToChannel(state, channel)
            if (isShared) {
                completeShare(channel)
            } else {
                sendEvent(PhilosopherTypeUiEvent.ShowActionFailedToast)
            }
        }
    }

    private suspend fun shareToChannel(
        state: PhilosopherTypeUiState,
        channel: ShareChannel
    ): Boolean {
        val shareUrl = state.shareUrl
        val shareImage = state.shareImage
        val kakaoShareContent = state.kakaoShareContent

        return when (channel) {
            ShareChannel.KAKAO -> {
                kakaoShareContent != null && contentSharer.shareToKakao(kakaoShareContent)
            }

            ShareChannel.INSTAGRAM -> {
                shareImage != null && contentSharer.shareToInstagramStory(
                    image = shareImage,
                    background = InstagramStoryBackground.PHILOSOPHER_TYPE
                )
            }

            ShareChannel.LINK -> shareUrl != null && contentSharer.copyLink(shareUrl)
        }
    }

    private fun completeShare(channel: ShareChannel) {
        when (channel) {
            ShareChannel.KAKAO, ShareChannel.INSTAGRAM -> Unit

            ShareChannel.LINK -> sendEvent(PhilosopherTypeUiEvent.ShowLinkCopiedToast)
        }
    }

    private suspend fun createKakaoShareContent(
        state: PhilosopherTypeUiState,
        image: ImageBitmap,
        shareUrl: String
    ): KakaoShareContent? {
        val loadState = state.loadState as? PhilosopherTypeLoadState.Loaded ?: return null
        val philosopher = loadState.philosopherType.myPhilosopher
        val imageUrl = contentSharer.uploadKakaoImage(image) ?: return null

        return KakaoShareContent(
            title = getString(
                Res.string.share_kakao_philosopher_type_title,
                philosopher.philosopherLabel
            ),
            description = philosopher.description,
            imageUrl = imageUrl,
            linkUrl = shareUrl,
            buttonTitle = getString(Res.string.share_kakao_philosopher_type_button)
        )
    }
}