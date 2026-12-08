package com.picke.presentation.share

import com.picke.presentation.ui.component.dialog.ShareChannel

data class ShareUiState(
    val channels: List<ShareChannel> = emptyList(),
    val shareUrl: String? = null,
    val kakaoShareContent: KakaoShareContent? = null,
    val isDialogVisible: Boolean = false
)