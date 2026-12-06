package com.picke.presentation.ui.my.philosophertype.model

import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.share.KakaoShareContent
import com.picke.presentation.ui.component.dialog.ShareChannel

data class PhilosopherTypeUiState(
    val loadState: PhilosopherTypeLoadState = PhilosopherTypeLoadState.Loading,
    val isRequesting: Boolean = false,
    val shareChannels: List<ShareChannel> = emptyList(),
    val isShareDialogVisible: Boolean = false,
    val isShareCaptureRequested: Boolean = false,
    val shareImage: ImageBitmap? = null,
    val shareUrl: String? = null,
    val kakaoShareContent: KakaoShareContent? = null
) {
    internal val isShareContentFetchNeeded: Boolean
        get() = (shareUrl == null || kakaoShareContent == null) && !isRequesting
}