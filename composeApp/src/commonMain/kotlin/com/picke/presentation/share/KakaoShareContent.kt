package com.picke.presentation.share

import com.picke.resources.Res
import com.picke.resources.share_kakao_battle_button
import com.picke.resources.share_kakao_battle_title
import com.picke.resources.share_kakao_philosopher_type_button
import com.picke.resources.share_kakao_philosopher_type_title
import org.jetbrains.compose.resources.getString

data class KakaoShareContent(
    val title: String,
    val description: String,
    val imageUrl: String,
    val linkUrl: String,
    val buttonTitle: String
)

suspend fun createBattleKakaoShareContent(
    title: String,
    description: String,
    thumbnailUrl: String?,
    shareUrl: String
): KakaoShareContent? {
    val imageUrl = thumbnailUrl ?: return null

    return KakaoShareContent(
        title = getString(Res.string.share_kakao_battle_title, title),
        description = description,
        imageUrl = imageUrl,
        linkUrl = shareUrl,
        buttonTitle = getString(Res.string.share_kakao_battle_button)
    )
}

suspend fun createPhilosopherTypeKakaoShareContent(
    philosopherLabel: String,
    description: String,
    imageUrl: String?,
    shareUrl: String
): KakaoShareContent? {
    if (imageUrl == null) return null

    return KakaoShareContent(
        title = getString(Res.string.share_kakao_philosopher_type_title, philosopherLabel),
        description = description,
        imageUrl = imageUrl,
        linkUrl = shareUrl,
        buttonTitle = getString(Res.string.share_kakao_philosopher_type_button)
    )
}