package com.picke.presentation.ui.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.BattleOpinionBox
import com.picke.presentation.ui.home.model.HomeNewBattleUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.home_audio_minutes
import com.picke.resources.home_best_battle_tag
import com.picke.resources.home_new_battle_versus
import com.picke.resources.ic_clock
import com.picke.resources.ic_eye
import com.picke.resources.missing_value
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object NewBattleCardDimens {
    val versusCircleSize = 28.dp
}

private const val SUMMARY_MAX_LINES = 2

@Composable
fun NewBattleCard(
    item: HomeNewBattleUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tag = item.tags.firstOrNull() ?: stringResource(Res.string.missing_value)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusTokens.default))
            .background(PickeTheme.colors.surfaceBeigeDefault)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
            .clickable { onClick() }
            .padding(SpacingTokens.s12)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(RadiusTokens.default),
                color = PickeTheme.colors.borderBeigeDefault
            ) {
                Text(
                    text = stringResource(Res.string.home_best_battle_tag, tag),
                    modifier = Modifier.padding(
                        horizontal = SpacingTokens.s6,
                        vertical = SpacingTokens.s2
                    ),
                    color = PickeTheme.colors.primary500,
                    style = PickeTheme.typography.captionLgMedium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(Res.drawable.ic_clock),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconXs),
                    tint = PickeTheme.colors.gray400
                )

                Spacer(modifier = Modifier.width(SpacingTokens.s4))
                Text(
                    text = stringResource(Res.string.home_audio_minutes, item.audioMinutesText),
                    color = PickeTheme.colors.gray400,
                    style = PickeTheme.typography.captionLgMedium
                )

                Spacer(modifier = Modifier.width(SpacingTokens.s8))
                Icon(
                    painter = painterResource(Res.drawable.ic_eye),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconXs),
                    tint = PickeTheme.colors.gray400
                )

                Spacer(modifier = Modifier.width(SpacingTokens.s4))
                Text(
                    text = item.viewCountText,
                    color = PickeTheme.colors.gray400,
                    style = PickeTheme.typography.captionLgMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s12))
        Text(
            text = item.title,
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodySmSemiBold
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s6))
        Text(
            text = item.summary,
            color = PickeTheme.colors.gray400,
            overflow = TextOverflow.Ellipsis,
            maxLines = SUMMARY_MAX_LINES,
            minLines = 1,
            style = PickeTheme.typography.captionLgMedium
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s8))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BattleOpinionBox(
                opinion = item.optionATitle,
                name = item.philosopherA,
                imageUrl = item.philosopherAImageUrl,
                modifier = Modifier.weight(1f)
            )

            Surface(
                modifier = Modifier
                    .padding(SpacingTokens.s6)
                    .size(NewBattleCardDimens.versusCircleSize),
                shape = CircleShape,
                color = PickeTheme.colors.secondary200
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(Res.string.home_new_battle_versus),
                        color = PickeTheme.colors.textDefault,
                        style = PickeTheme.typography.captionSmSemiBold
                    )
                }
            }

            BattleOpinionBox(
                opinion = item.optionBTitle,
                name = item.philosopherB,
                imageUrl = item.philosopherBImageUrl,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NewBattleCardPreview() {
    PickeTheme {
        NewBattleCard(
            item = DummyData.dummyNewBattles.first(),
            onClick = {}
        )
    }
}