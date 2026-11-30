package com.picke.presentation.ui.vote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.picke.presentation.ui.component.dialog.ShareChannel
import platform.UIKit.UIPasteboard

@Composable
actual fun rememberBattleSharer(): BattleSharer = remember { IosBattleSharer() }

private class IosBattleSharer : BattleSharer {

    override val channels: List<ShareChannel> = listOf(ShareChannel.LINK)

    override suspend fun copyLink(url: String): Boolean {
        UIPasteboard.generalPasteboard.string = url
        return true
    }
}