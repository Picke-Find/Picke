package com.picke.presentation.ui.todaybattle.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.ui.todaybattle.model.TodayBattleOptionUiModel
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.today_battle_option_stance
import org.jetbrains.compose.resources.stringResource

internal object TodayBattleOptionCardDimens {
    val minHeight = 140.dp
    val stanceTopSpacing = 10.dp
}

@Composable
fun TodayBattleOptionCard(
    option: TodayBattleOptionUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)
    val backgroundColor =
        if (isSelected) PickeTheme.colors.colorElementGrayDarker else PickeTheme.colors.colorElementGrayDark
    val borderColor = if (isSelected) PickeTheme.colors.colorBorderSecondary else Color.Transparent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = TodayBattleOptionCardDimens.minHeight)
            .clip(shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = borderColor,
                shape = shape
            )
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingTokens.s20, vertical = SpacingTokens.s24),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = option.representative,
            color = PickeTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.captionSmBold
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s8))
        Text(
            text = option.title,
            color = PickeTheme.colors.colorTextInverse,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.headingMd
        )

        Spacer(modifier = Modifier.height(TodayBattleOptionCardDimens.stanceTopSpacing))
        Text(
            text = stringResource(Res.string.today_battle_option_stance, option.stance),
            color = PickeTheme.colors.colorTextMuted,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

@Preview(name = "선택함", showBackground = true)
@Composable
private fun TodayBattleOptionCardPreview() {
    PickeTheme {
        TodayBattleOptionCard(
            option = DummyData.dummyTodayBattle.options.first(),
            isSelected = true,
            onClick = {}
        )
    }
}

@Preview(name = "선택 안 함", showBackground = true)
@Composable
private fun TodayBattleOptionCardUnselectedPreview() {
    PickeTheme {
        TodayBattleOptionCard(
            option = DummyData.dummyTodayBattle.options.first(),
            isSelected = false,
            onClick = {}
        )
    }
}