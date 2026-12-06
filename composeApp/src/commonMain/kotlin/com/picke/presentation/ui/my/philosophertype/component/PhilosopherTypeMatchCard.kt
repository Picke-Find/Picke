package com.picke.presentation.ui.my.philosophertype.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherCardUiModel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherMatchType
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_best
import com.picke.resources.ic_worst
import com.picke.resources.my_best
import com.picke.resources.my_worst
import com.picke.resources.philosopher_type_name
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PhilosopherTypeMatchCard(
    philosopher: PhilosopherCardUiModel,
    matchType: PhilosopherMatchType,
    modifier: Modifier = Modifier
) {
    val isBest = matchType == PhilosopherMatchType.BEST
    val iconTint = if (isBest) PickeTheme.colors.textSecondary else PickeTheme.colors.textMuted
    val labelColor = if (isBest) PickeTheme.colors.textSecondary else PickeTheme.colors.textSubtler

    val icon = painterResource(if (isBest) Res.drawable.ic_best else Res.drawable.ic_worst)
    val label = stringResource(if (isBest) Res.string.my_best else Res.string.my_worst)

    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .clip(shape)
            .background(PickeTheme.colors.colorSurfaceWhite)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(ComponentNumberTokens.iconSm),
                tint = iconTint
            )
            Text(
                text = label,
                color = labelColor,
                style = PickeTheme.typography.captionSmBold
            )
        }

        ProfileImage(
            imageUrl = philosopher.imageUrl,
            size = ComponentNumberTokens.avatarMd,
            kind = ProfileImageKind.PHILOSOPHER
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(
                    Res.string.philosopher_type_name,
                    philosopher.philosopherLabel
                ),
                color = PickeTheme.colors.colorTextBasic,
                style = PickeTheme.typography.bodyXsSemiBold
            )
            Text(
                text = philosopher.description,
                color = PickeTheme.colors.textMuted,
                textAlign = TextAlign.Center,
                style = PickeTheme.typography.captionMdRegular
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeMatchCardPreview() {
    PickeTheme {
        Row(
            modifier = Modifier.padding(SpacingTokens.s16),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            PhilosopherTypeMatchCard(
                philosopher = DummyData.dummyPhilosopherType.bestMatch,
                matchType = PhilosopherMatchType.BEST,
                modifier = Modifier.weight(1f)
            )
            PhilosopherTypeMatchCard(
                philosopher = DummyData.dummyPhilosopherType.worstMatch,
                matchType = PhilosopherMatchType.WORST,
                modifier = Modifier.weight(1f)
            )
        }
    }
}