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
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController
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
                    executionParams = content.executionParams,
                    buttonTitle = content.buttonTitle,
                    onComplete = { isShared -> continuation.resume(isShared) }
                )
            } else {
                bridge.shareFeed(
                    title = content.title,
                    description = content.description,
                    imageUrl = imageUrl,
                    linkUrl = content.linkUrl,
                    executionParams = content.executionParams,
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

    override suspend fun shareText(title: String, text: String): Boolean {
        val presenter = topViewController() ?: return false
        val activityViewController = UIActivityViewController(
            activityItems = listOf(text),
            applicationActivities = null
        )
        activityViewController.popoverPresentationController?.sourceView = presenter.view
        presenter.presentViewController(
            viewControllerToPresent = activityViewController,
            animated = true,
            completion = null
        )
        return true
    }

    override suspend fun copyText(text: String): Boolean {
        UIPasteboard.generalPasteboard.string = text
        return true
    }
}

private fun topViewController(): UIViewController? {
    val keyWindow = UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { windowScene -> windowScene.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { window -> window.isKeyWindow() }
    var viewController = keyWindow?.rootViewController
    while (viewController?.presentedViewController != null) {
        viewController = viewController.presentedViewController
    }
    return viewController
}

private fun ImageBitmap.encodeToPngData(): NSData? {
    val pngBytes =
        Image.makeFromBitmap(asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes
            ?: return null

    return pngBytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = pngBytes.size.toULong())
    }
}