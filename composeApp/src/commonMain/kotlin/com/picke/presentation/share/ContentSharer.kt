package com.picke.presentation.share

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

interface ContentSharer {

    val channels: List<ShareChannel>

    suspend fun uploadKakaoImage(image: ImageBitmap): String?

    suspend fun shareToKakao(content: KakaoShareContent): Boolean

    suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean

    suspend fun shareText(title: String, text: String): Boolean

    suspend fun copyText(text: String): Boolean
}

@Composable
expect fun rememberContentSharer(): ContentSharer