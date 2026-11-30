package com.picke.presentation.ui.vote

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.kakao.sdk.share.ShareClient
import com.kakao.sdk.template.model.Button
import com.kakao.sdk.template.model.Content
import com.kakao.sdk.template.model.FeedTemplate
import com.kakao.sdk.template.model.Link
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.vote.model.KakaoShareContent
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val CLIP_LABEL = "battle_link"

@Composable
actual fun rememberBattleSharer(): BattleSharer {
    val applicationContext = LocalContext.current.applicationContext

    return remember(applicationContext) { AndroidBattleSharer(applicationContext) }
}

private class AndroidBattleSharer(
    private val context: Context
) : BattleSharer {

    override val channels: List<ShareChannel> = listOf(ShareChannel.KAKAO, ShareChannel.LINK)

    override suspend fun shareToKakao(content: KakaoShareContent): Boolean {
        val link = Link(webUrl = content.linkUrl, mobileWebUrl = content.linkUrl)
        val template = FeedTemplate(
            content = Content(
                title = content.title,
                imageUrl = content.imageUrl,
                link = link,
                description = content.description
            ),
            buttons = listOf(Button(title = content.buttonTitle, link = link))
        )
        val sharingIntent = createKakaoSharingIntent(template) ?: return false
        context.startActivity(sharingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }

    override suspend fun copyLink(url: String): Boolean {
        val clipboardManager =
            context.getSystemService(ClipboardManager::class.java) ?: return false
        clipboardManager.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL, url))
        return true
    }

    private suspend fun createKakaoSharingIntent(template: FeedTemplate): Intent? =
        suspendCancellableCoroutine { continuation ->
            ShareClient.instance.shareDefault(context, template) { result, _ ->
                continuation.resume(result?.intent)
            }
        }
}