package com.picke.presentation.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.UIKit.UIPasteboard
import kotlin.coroutines.resume

@Composable
actual fun rememberContentSharer(): ContentSharer {
    val kakaoShareBridge = LocalKakaoShareBridge.current

    return remember(kakaoShareBridge) { IosContentSharer(kakaoShareBridge) }
}

private class IosContentSharer(
    private val kakaoShareBridge: KakaoShareBridge?
) : ContentSharer {

    override val channels: List<ShareChannel> = listOf(ShareChannel.KAKAO, ShareChannel.LINK)

    override suspend fun shareToKakao(content: KakaoShareContent): Boolean {
        val bridge = kakaoShareBridge ?: return false

        return suspendCancellableCoroutine { continuation ->
            bridge.shareFeed(
                title = content.title,
                description = content.description,
                imageUrl = content.imageUrl,
                linkUrl = content.linkUrl,
                buttonTitle = content.buttonTitle,
                onComplete = { isShared -> continuation.resume(isShared) }
            )
        }
    }

    override suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean = false

    override suspend fun copyLink(url: String): Boolean {
        UIPasteboard.generalPasteboard.string = url
        return true
    }
}