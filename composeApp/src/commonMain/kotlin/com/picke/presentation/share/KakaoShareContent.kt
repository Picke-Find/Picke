package com.picke.presentation.share

import com.picke.presentation.deeplink.battleKakaoExecutionParams
import com.picke.presentation.deeplink.philosopherTypeKakaoExecutionParams
import com.picke.resources.Res
import com.picke.resources.share_kakao_battle_button
import com.picke.resources.share_kakao_battle_title
import com.picke.resources.share_kakao_philosopher_type_button
import com.picke.resources.share_kakao_philosopher_type_title
import org.jetbrains.compose.resources.getString

data class KakaoShareContent(
    val title: String,
    val description: String,
    val imageUrl: String?,
    val linkUrl: String,
    val executionParams: Map<String, String>,
    val buttonTitle: String
) {
    val text: String
        get() = "$title\n$description"
}

suspend fun createBattleKakaoShareContent(
    title: String,
    description: String,
    thumbnailUrl: String?,
    shareUrl: String,
    battleId: Long
): KakaoShareContent = KakaoShareContent(
    title = getString(Res.string.share_kakao_battle_title, title),
    description = description,
    imageUrl = thumbnailUrl,
    linkUrl = shareUrl,
    executionParams = battleKakaoExecutionParams(battleId),
    buttonTitle = getString(Res.string.share_kakao_battle_button)
)

suspend fun createPhilosopherTypeKakaoShareContent(
    philosopherLabel: String,
    description: String,
    imageUrl: String?,
    shareUrl: String,
    shareKey: String
): KakaoShareContent? {
    if (imageUrl == null) return null

    return KakaoShareContent(
        title = getString(Res.string.share_kakao_philosopher_type_title, philosopherLabel),
        description = description,
        imageUrl = imageUrl,
        linkUrl = shareUrl,
        executionParams = philosopherTypeKakaoExecutionParams(shareKey),
        buttonTitle = getString(Res.string.share_kakao_philosopher_type_button)
    )
}