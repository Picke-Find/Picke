package com.picke.presentation.ui.vote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import com.picke.config.AppConfig
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.vote.model.InstagramStoryBackground
import com.picke.presentation.ui.vote.model.KakaoShareContent
import kotlinx.coroutines.await
import kotlin.js.Promise

@Composable
actual fun rememberBattleSharer(): BattleSharer = remember { WebBattleSharer() }

private class WebBattleSharer : BattleSharer {

    override val channels: List<ShareChannel> = listOf(ShareChannel.KAKAO, ShareChannel.LINK)

    override suspend fun shareToKakao(content: KakaoShareContent): Boolean = try {
        sendKakaoFeed(
            appKey = AppConfig.KAKAO_JS_KEY,
            title = content.title,
            description = content.description,
            imageUrl = content.imageUrl,
            linkUrl = content.linkUrl,
            buttonTitle = content.buttonTitle
        )
    } catch (_: JsException) {
        false
    }

    override suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean = false

    override suspend fun copyLink(url: String): Boolean = try {
        writeClipboardText(url).await<JsAny?>()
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
    buttonTitle: String
): Boolean = js(
    """(() => {
        const kakao = window.Kakao;
        if (!kakao || !appKey) return false;
        if (!kakao.isInitialized()) kakao.init(appKey);
        const link = { mobileWebUrl: linkUrl, webUrl: linkUrl };
        kakao.Share.sendDefault({
            objectType: "feed",
            content: { title: title, description: description, imageUrl: imageUrl, link: link },
            buttons: [{ title: buttonTitle, link: link }]
        });
        return true;
    })()"""
)

private fun writeClipboardText(text: String): Promise<JsAny?> =
    js("navigator.clipboard.writeText(text)")