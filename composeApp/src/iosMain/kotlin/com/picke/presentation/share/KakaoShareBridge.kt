package com.picke.presentation.share

import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSData

interface KakaoShareBridge {

    fun uploadImage(
        imageData: NSData,
        onComplete: (String?) -> Unit
    )

    fun shareFeed(
        title: String,
        description: String,
        imageUrl: String,
        linkUrl: String,
        executionParams: Map<String, String>,
        buttonTitle: String,
        onComplete: (Boolean) -> Unit
    )

    fun shareText(
        text: String,
        linkUrl: String,
        executionParams: Map<String, String>,
        buttonTitle: String,
        onComplete: (Boolean) -> Unit
    )
}

val LocalKakaoShareBridge = staticCompositionLocalOf<KakaoShareBridge?> { null }