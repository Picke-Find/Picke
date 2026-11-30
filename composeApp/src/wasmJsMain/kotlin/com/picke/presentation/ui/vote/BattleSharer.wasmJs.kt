package com.picke.presentation.ui.vote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.picke.presentation.ui.component.dialog.ShareChannel
import kotlinx.coroutines.await
import kotlin.js.JsException
import kotlin.js.Promise

@Composable
actual fun rememberBattleSharer(): BattleSharer = remember { WebBattleSharer() }

private class WebBattleSharer : BattleSharer {

    override val channels: List<ShareChannel> = listOf(ShareChannel.LINK)

    override suspend fun copyLink(url: String): Boolean = try {
        writeClipboardText(url).await<JsAny?>()
        true
    } catch (_: JsException) {
        false
    }
}

private fun writeClipboardText(text: String): Promise<JsAny?> = js("navigator.clipboard.writeText(text)")