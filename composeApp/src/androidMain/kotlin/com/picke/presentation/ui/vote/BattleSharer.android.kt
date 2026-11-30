package com.picke.presentation.ui.vote

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.kakao.sdk.share.ShareClient
import com.kakao.sdk.template.model.Button
import com.kakao.sdk.template.model.Content
import com.kakao.sdk.template.model.FeedTemplate
import com.kakao.sdk.template.model.Link
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.vote.model.InstagramStoryBackground
import com.picke.presentation.ui.vote.model.KakaoShareContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume

private const val CLIP_LABEL = "battle_link"
private const val FILE_PROVIDER_SUFFIX = ".fileprovider"
private const val SHARED_IMAGE_DIRECTORY = "shared_images"
private const val INSTAGRAM_IMAGE_FILE_NAME = "instagram_battle_story.png"
private const val PNG_MIME_TYPE = "image/png"
private const val PNG_QUALITY = 100
private const val INSTAGRAM_PACKAGE = "com.instagram.android"
private const val INSTAGRAM_STORY_ACTION = "com.instagram.share.ADD_TO_STORY"
private const val INSTAGRAM_EXTRA_STICKER = "interactive_asset_uri"
private const val INSTAGRAM_EXTRA_TOP_COLOR = "top_background_color"
private const val INSTAGRAM_EXTRA_BOTTOM_COLOR = "bottom_background_color"
private const val INSTAGRAM_LIGHT_BACKGROUND = "#FFFFFF"
private const val INSTAGRAM_DARK_BACKGROUND = "#000000"

@Composable
actual fun rememberBattleSharer(): BattleSharer {
    val applicationContext = LocalContext.current.applicationContext

    return remember(applicationContext) { AndroidBattleSharer(applicationContext) }
}

private class AndroidBattleSharer(
    private val context: Context
) : BattleSharer {

    override val channels: List<ShareChannel> =
        listOf(ShareChannel.KAKAO, ShareChannel.INSTAGRAM, ShareChannel.LINK)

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

    override suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean {
        val imageFile = saveToCache(image.asAndroidBitmap()) ?: return false
        val authority = context.packageName + FILE_PROVIDER_SUFFIX
        val imageUri = FileProvider.getUriForFile(context, authority, imageFile)
        val backgroundColor = background.colorHex()
        val intent = Intent(INSTAGRAM_STORY_ACTION)
            .setType(PNG_MIME_TYPE)
            .putExtra(INSTAGRAM_EXTRA_STICKER, imageUri)
            .putExtra(INSTAGRAM_EXTRA_TOP_COLOR, backgroundColor)
            .putExtra(INSTAGRAM_EXTRA_BOTTOM_COLOR, backgroundColor)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        if (context.packageManager.resolveActivity(intent, 0) == null) return false

        context.grantUriPermission(
            INSTAGRAM_PACKAGE,
            imageUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        context.startActivity(intent)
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

    private suspend fun saveToCache(bitmap: Bitmap): File? = withContext(Dispatchers.IO) {
        try {
            val directory = File(context.cacheDir, SHARED_IMAGE_DIRECTORY).apply { mkdirs() }
            val file = File(directory, INSTAGRAM_IMAGE_FILE_NAME)
            file.outputStream().use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream)
            }
            file
        } catch (_: IOException) {
            null
        }
    }
}

private fun InstagramStoryBackground.colorHex(): String = when (this) {
    InstagramStoryBackground.LIGHT -> INSTAGRAM_LIGHT_BACKGROUND

    InstagramStoryBackground.DARK -> INSTAGRAM_DARK_BACKGROUND
}