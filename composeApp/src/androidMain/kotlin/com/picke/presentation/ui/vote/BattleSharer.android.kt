package com.picke.presentation.ui.vote

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.picke.presentation.ui.component.dialog.ShareChannel

private const val CLIP_LABEL = "battle_link"

@Composable
actual fun rememberBattleSharer(): BattleSharer {
    val applicationContext = LocalContext.current.applicationContext

    return remember(applicationContext) { AndroidBattleSharer(applicationContext) }
}

private class AndroidBattleSharer(
    private val context: Context
) : BattleSharer {

    override val channels: List<ShareChannel> = listOf(ShareChannel.LINK)

    override suspend fun copyLink(url: String): Boolean {
        val clipboardManager = context.getSystemService(ClipboardManager::class.java) ?: return false
        clipboardManager.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL, url))
        return true
    }
}