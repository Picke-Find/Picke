package com.picke.presentation.ui.vote.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.resources.Res
import com.picke.resources.class_detail_view_result
import com.picke.resources.postvote
import com.picke.resources.prevote
import com.picke.resources.vote_post_description
import org.jetbrains.compose.resources.StringResource

internal data class VoteScreenStyle(
    val submitText: StringResource,
    val containerColor: Color,
    val titleColor: Color,
    val descriptionColor: Color,
    val fixedDescription: StringResource?,
    val shimmerBaseColor: Color?,
    val shimmerHighlightColor: Color?,
    val loadingBackIconColor: Color,
    val topBarTitle: String? = null,
    val isShareVisible: Boolean = true,
    val isOptionImageVisible: Boolean = true,
    val isOptionVisible: Boolean = true,
    val deadlineText: String? = null
)

@Composable
internal fun voteScreenStyle(
    voteType: VoteType,
    classInfo: VoteClassInfoUiModel? = null
): VoteScreenStyle {
    val style = voteTypeStyle(voteType)
    if (classInfo == null) return style

    val submitText = if (classInfo.isResultView) {
        Res.string.class_detail_view_result
    } else {
        style.submitText
    }

    return style.copy(
        submitText = submitText,
        fixedDescription = null,
        topBarTitle = classInfo.className,
        isShareVisible = false,
        isOptionImageVisible = !classInfo.isAiBattle,
        isOptionVisible = !classInfo.isResultView,
        deadlineText = classInfo.deadlineText
    )
}

@Composable
private fun voteTypeStyle(voteType: VoteType): VoteScreenStyle = when (voteType) {
    VoteType.PRE -> {
        VoteScreenStyle(
            submitText = Res.string.prevote,
            containerColor = PickeTheme.colors.surfaceBeigeDefault,
            titleColor = PickeTheme.colors.colorTextBasic,
            descriptionColor = PickeTheme.colors.colorTextBody,
            fixedDescription = null,
            shimmerBaseColor = null,
            shimmerHighlightColor = null,
            loadingBackIconColor = PickeTheme.colors.textDefault
        )
    }

    VoteType.POST -> {
        VoteScreenStyle(
            submitText = Res.string.postvote,
            // TODO: 토큰 동기화 - 최종 투표 화면 검정(#000000)
            containerColor = PickeTheme.colors.gray900,
            titleColor = PickeTheme.colors.colorTextInverse,
            descriptionColor = PickeTheme.colors.colorTextMuted,
            fixedDescription = Res.string.vote_post_description,
            shimmerBaseColor = PickeTheme.colors.gray600,
            shimmerHighlightColor = PickeTheme.colors.gray400,
            loadingBackIconColor = PickeTheme.colors.colorIconInverse
        )
    }
}