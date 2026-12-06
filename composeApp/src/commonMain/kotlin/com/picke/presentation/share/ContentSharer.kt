package com.picke.presentation.share

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel

interface ContentSharer {

    val channels: List<ShareChannel>

    suspend fun uploadKakaoImage(image: ImageBitmap): String?

    suspend fun shareToKakao(content: KakaoShareContent): Boolean

    suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean

    suspend fun copyLink(url: String): Boolean
}

@Composable
expect fun rememberContentSharer(): ContentSharer