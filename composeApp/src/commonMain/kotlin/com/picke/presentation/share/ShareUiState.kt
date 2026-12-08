package com.picke.presentation.share

data class ShareUiState(
    val channels: List<ShareChannel> = emptyList(),
    val shareUrl: String? = null,
    val kakaoShareContent: KakaoShareContent? = null,
    val isDialogVisible: Boolean = false
)