package com.picke.presentation.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import com.picke.config.AppConfig
import com.picke.presentation.util.encodeUriComponent
import kotlinx.coroutines.await
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.khronos.webgl.Uint8Array
import org.khronos.webgl.set
import kotlin.js.Promise

@Composable
actual fun rememberContentSharer(): ContentSharer = remember { WebContentSharer() }

private class WebContentSharer : ContentSharer {

    override val channels: List<ShareChannel> = listOf(ShareChannel.KAKAO, ShareChannel.LINK)

    override suspend fun uploadKakaoImage(image: ImageBitmap): String? {
        val pngBytes = image.encodeToPng() ?: return null

        return try {
            uploadKakaoImageFile(AppConfig.KAKAO_JS_KEY, pngBytes.toUint8Array())
                .await<JsString?>()
                ?.toString()
        } catch (_: JsException) {
            null
        }
    }

    override suspend fun shareToKakao(content: KakaoShareContent): Boolean = try {
        val imageUrl = content.imageUrl
        val executionParams = content.executionParams.toQueryString()
        if (imageUrl == null) {
            sendKakaoText(
                appKey = AppConfig.KAKAO_JS_KEY,
                text = content.text,
                linkUrl = content.linkUrl,
                executionParams = executionParams,
                buttonTitle = content.buttonTitle
            )
        } else {
            sendKakaoFeed(
                appKey = AppConfig.KAKAO_JS_KEY,
                title = content.title,
                description = content.description,
                imageUrl = imageUrl,
                linkUrl = content.linkUrl,
                executionParams = executionParams,
                buttonTitle = content.buttonTitle
            )
        }
    } catch (_: JsException) {
        false
    }

    override suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean = false

    override suspend fun shareText(title: String, text: String): Boolean {
        if (!isTextShareSupported()) return false

        return try {
            openTextShare(title = title, text = text).await<JsAny?>()
            true
        } catch (_: JsException) {
            true
        }
    }

    override suspend fun copyText(text: String): Boolean = try {
        writeClipboardText(text).await<JsAny?>()
        true
    } catch (_: JsException) {
        false
    }
}

private fun sendKakaoFeed(
    appKey: String,
    title: String,
    description: String,
    imageUrl: String,
    linkUrl: String,
    executionParams: String,
    buttonTitle: String
): Boolean = js(
    """(() => {
        const kakao = window.Kakao;
        if (!kakao || !appKey) return false;
        if (!kakao.isInitialized()) kakao.init(appKey);
        const link = {
            mobileWebUrl: linkUrl,
            webUrl: linkUrl,
            androidExecutionParams: executionParams,
            iosExecutionParams: executionParams
        };
        kakao.Share.sendDefault({
            objectType: "feed",
            content: { title: title, description: description, imageUrl: imageUrl, link: link },
            buttons: [{ title: buttonTitle, link: link }]
        });
        return true;
    })()"""
)

private fun sendKakaoText(
    appKey: String,
    text: String,
    linkUrl: String,
    executionParams: String,
    buttonTitle: String
): Boolean = js(
    """(() => {
        const kakao = window.Kakao;
        if (!kakao || !appKey) return false;
        if (!kakao.isInitialized()) kakao.init(appKey);
        const link = {
            mobileWebUrl: linkUrl,
            webUrl: linkUrl,
            androidExecutionParams: executionParams,
            iosExecutionParams: executionParams
        };
        kakao.Share.sendDefault({
            objectType: "text",
            text: text,
            link: link,
            buttons: [{ title: buttonTitle, link: link }]
        });
        return true;
    })()"""
)

private fun Map<String, String>.toQueryString(): String =
    entries.joinToString(separator = "&") { (key, value) -> "$key=${encodeUriComponent(value)}" }

private fun ImageBitmap.encodeToPng(): ByteArray? =
    Image.makeFromBitmap(asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes

private fun ByteArray.toUint8Array(): Uint8Array {
    val array = Uint8Array(size)
    forEachIndexed { index, byte -> array[index] = byte }
    return array
}

private fun uploadKakaoImageFile(appKey: String, pngBytes: Uint8Array): Promise<JsString?> = js(
    """(() => {
        const kakao = window.Kakao;
        if (!kakao || !appKey) return Promise.resolve(null);
        if (!kakao.isInitialized()) kakao.init(appKey);
        const file = new File([pngBytes], "kakao_share.png", { type: "image/png" });
        return kakao.Share.uploadImage({ file: [file] })
            .then((result) => result.infos.original.url);
    })()"""
)

private fun writeClipboardText(text: String): Promise<JsAny?> =
    js("navigator.clipboard.writeText(text)")

private fun isTextShareSupported(): Boolean = js("typeof navigator.share === 'function'")

private fun openTextShare(title: String, text: String): Promise<JsAny?> =
    js("navigator.share({ title: title, text: text })")