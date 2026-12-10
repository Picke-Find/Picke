package com.picke.presentation.ui.vote.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.ui.vote.model.BattleOptionUiModel
import com.picke.presentation.util.DummyData

private const val UNSELECTED_CONTENT_ALPHA = 0.8f

@Composable
fun VoteOptionCard(
    option: BattleOptionUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isImageVisible: Boolean = true
) {
    val shape = RoundedCornerShape(RadiusTokens.default)
    val backgroundColor =
        if (isSelected) PickeTheme.colors.colorElementBeigeLighter else PickeTheme.colors.colorElementBeigeLight
    val borderColor = if (isSelected) PickeTheme.colors.colorBorderSecondary else PickeTheme.colors.colorBorderBeige
    val contentAlpha = if (isSelected) 1f else UNSELECTED_CONTENT_ALPHA

    Column(
        modifier = modifier
            .alpha(contentAlpha)
            .clip(shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = borderColor,
                shape = shape
            )
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingTokens.s12, vertical = SpacingTokens.s8),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isImageVisible) {
            ProfileImage(
                imageUrl = option.imageUrl,
                size = ComponentNumberTokens.avatarMd,
                kind = ProfileImageKind.PHILOSOPHER,
                backgroundColor = PickeTheme.colors.colorSurfaceBeigeDarker
            )

            Spacer(modifier = Modifier.height(SpacingTokens.s12))
        }

        Text(
            text = option.title,
            color = PickeTheme.colors.colorTextBasic,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmSemiBold
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s2))
        Text(
            text = option.representative,
            color = PickeTheme.colors.colorTextMuted,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

@Preview(name = "선택함", showBackground = true)
@Composable
private fun VoteOptionCardPreview() {
    PickeTheme {
        VoteOptionCard(
            option = DummyData.dummyBattleDetail.options.first(),
            isSelected = true,
            onClick = {}
        )
    }
}

@Preview(name = "선택 안 함", showBackground = true)
@Composable
private fun VoteOptionCardUnselectedPreview() {
    PickeTheme {
        VoteOptionCard(
            option = DummyData.dummyBattleDetail.options.first(),
            isSelected = false,
            onClick = {}
        )
    }
}

@Preview(name = "이미지 없음", showBackground = true)
@Composable
private fun VoteOptionCardNoImagePreview() {
    PickeTheme {
        VoteOptionCard(
            option = DummyData.dummyBattleDetail.options.first(),
            isSelected = false,
            onClick = {},
            isImageVisible = false
        )
    }
}