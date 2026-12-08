package com.picke.presentation.ui.my.philosophertype

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.config.AppConfig
import com.picke.domain.feature.mypage.usecase.GetPhilosopherTypeUseCase
import com.picke.domain.feature.share.usecase.GetPhilosopherTypeShareKeyUseCase
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.share.InstagramStoryBackground
import com.picke.presentation.share.ShareResult
import com.picke.presentation.share.ShareUiState
import com.picke.presentation.share.createPhilosopherTypeKakaoShareContent
import com.picke.presentation.share.share
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeLoadState
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeMutation
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiAction
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiEvent
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiState
import com.picke.presentation.ui.my.philosophertype.model.toUiModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val PHILOSOPHER_TYPE_SHARE_PATH = "recap/"

class PhilosopherTypeViewModel(
    private val contentSharer: ContentSharer,
    private val getPhilosopherTypeUseCase: GetPhilosopherTypeUseCase,
    private val getPhilosopherTypeShareKeyUseCase: GetPhilosopherTypeShareKeyUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(PhilosopherTypeUiState(share = ShareUiState(channels = contentSharer.channels)))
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
        val loadState = state.loadState
        if (loadState !is PhilosopherTypeLoadState.Loaded) {
            _uiState.update { reduce(it, PhilosopherTypeMutation.RequestFailed) }
            return
        }
        val philosopher = loadState.philosopherType.myPhilosopher

        viewModelScope.launch {
            getPhilosopherTypeShareKeyUseCase()
                .onSuccess { shareKey ->
                    val shareUrl =
                        "${AppConfig.API_BASE_URL}$PHILOSOPHER_TYPE_SHARE_PATH${shareKey.shareKey}"
                    val kakaoShareContent = createPhilosopherTypeKakaoShareContent(
                        philosopherLabel = philosopher.philosopherLabel,
                        description = philosopher.description,
                        imageUrl = contentSharer.uploadKakaoImage(image),
                        shareUrl = shareUrl
                    )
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
            val shareResult = contentSharer.share(
                channel = channel,
                shareUrl = state.share.shareUrl,
                kakaoShareContent = state.share.kakaoShareContent,
                instagramImage = state.shareImage,
                instagramBackground = InstagramStoryBackground.PHILOSOPHER_TYPE
            )
            when (shareResult) {
                ShareResult.SHARED -> Unit

                ShareResult.LINK_COPIED -> sendEvent(PhilosopherTypeUiEvent.ShowLinkCopiedToast)

                ShareResult.FAILED -> sendEvent(PhilosopherTypeUiEvent.ShowActionFailedToast)
            }
        }
    }
}