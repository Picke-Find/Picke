package com.picke.presentation.ui.vote

import androidx.compose.runtime.staticCompositionLocalOf

interface KakaoShareBridge {

    fun shareFeed(
        title: String,
        description: String,
        imageUrl: String,
        linkUrl: String,
        buttonTitle: String,
        onComplete: (Boolean) -> Unit
    )
}

val LocalKakaoShareBridge = staticCompositionLocalOf<KakaoShareBridge?> { null }