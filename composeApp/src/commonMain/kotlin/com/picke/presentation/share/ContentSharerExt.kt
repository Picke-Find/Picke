package com.picke.presentation.share

import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel

enum class ShareResult {
    SHARED,
    LINK_COPIED,
    FAILED
}

suspend fun ContentSharer.share(
    channel: ShareChannel,
    shareUrl: String?,
    kakaoShareContent: KakaoShareContent?,
    instagramImage: ImageBitmap?,
    instagramBackground: InstagramStoryBackground
): ShareResult {
    val isShared = when (channel) {
        ShareChannel.KAKAO -> kakaoShareContent != null && shareToKakao(kakaoShareContent)

        ShareChannel.INSTAGRAM -> {
            instagramImage != null && shareToInstagramStory(
                image = instagramImage,
                background = instagramBackground
            )
        }

        ShareChannel.LINK -> shareUrl != null && copyLink(shareUrl)
    }

    return when {
        !isShared -> ShareResult.FAILED

        channel == ShareChannel.LINK -> ShareResult.LINK_COPIED

        else -> ShareResult.SHARED
    }
}