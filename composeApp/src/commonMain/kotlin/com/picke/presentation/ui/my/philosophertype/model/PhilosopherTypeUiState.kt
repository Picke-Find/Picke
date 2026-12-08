package com.picke.presentation.ui.my.philosophertype.model

import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.share.ShareUiState

data class PhilosopherTypeUiState(
    val loadState: PhilosopherTypeLoadState = PhilosopherTypeLoadState.Loading,
    val isRequesting: Boolean = false,
    val share: ShareUiState = ShareUiState(),
    val isShareCaptureRequested: Boolean = false,
    val shareImage: ImageBitmap? = null
) {
    internal val isShareContentFetchNeeded: Boolean
        get() = (share.shareUrl == null || share.kakaoShareContent == null) && !isRequesting
}