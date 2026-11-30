package com.picke.presentation.ui.vote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.vote.model.InstagramStoryBackground
import com.picke.presentation.ui.vote.model.KakaoShareContent
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.UIKit.UIPasteboard
import kotlin.coroutines.resume

@Composable
actual fun rememberBattleSharer(): BattleSharer {
    val kakaoShareBridge = LocalKakaoShareBridge.current

    return remember(kakaoShareBridge) { IosBattleSharer(kakaoShareBridge) }
}

private class IosBattleSharer(
    private val kakaoShareBridge: KakaoShareBridge?
) : BattleSharer {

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