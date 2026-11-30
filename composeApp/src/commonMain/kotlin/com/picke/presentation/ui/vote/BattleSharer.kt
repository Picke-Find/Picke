package com.picke.presentation.ui.vote

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.vote.model.InstagramStoryBackground
import com.picke.presentation.ui.vote.model.KakaoShareContent

interface BattleSharer {

    val channels: List<ShareChannel>

    suspend fun shareToKakao(content: KakaoShareContent): Boolean

    suspend fun shareToInstagramStory(
        image: ImageBitmap,
        background: InstagramStoryBackground
    ): Boolean

    suspend fun copyLink(url: String): Boolean
}

@Composable
expect fun rememberBattleSharer(): BattleSharer