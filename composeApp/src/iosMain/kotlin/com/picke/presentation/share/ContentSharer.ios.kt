package com.picke.presentation.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.create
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

    override suspend fun uploadKakaoImage(image: ImageBitmap): String? {
        val bridge = kakaoShareBridge ?: return null
        val imageData = image.encodeToPngData() ?: return null

        return suspendCancellableCoroutine { continuation ->
            bridge.uploadImage(
                imageData = imageData,
                onComplete = { imageUrl -> continuation.resume(imageUrl) }
            )
        }
    }

    override suspend fun shareToKakao(content: KakaoShareContent): Boolean {
        val bridge = kakaoShareBridge ?: return false

        val imageUrl = content.imageUrl

        return suspendCancellableCoroutine { continuation ->
            if (imageUrl == null) {
                bridge.shareText(
                    text = content.text,
                    linkUrl = content.linkUrl,
                    buttonTitle = content.buttonTitle,
                    onComplete = { isShared -> continuation.resume(isShared) }
                )
            } else {
                bridge.shareFeed(
                    title = content.title,
                    description = content.description,
                    imageUrl = imageUrl,
                    linkUrl = content.linkUrl,
                    buttonTitle = content.buttonTitle,
                    onComplete = { isShared -> continuation.resume(isShared) }
                )
            }
        }
    }

    override suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean = false

    override suspend fun copyText(text: String): Boolean {
        UIPasteboard.generalPasteboard.string = text
        return true
    }
}

private fun ImageBitmap.encodeToPngData(): NSData? {
    val pngBytes =
        Image.makeFromBitmap(asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes
            ?: return null

    return pngBytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = pngBytes.size.toULong())
    }
}