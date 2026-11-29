package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.missing_value
import org.jetbrains.compose.resources.stringResource

@Composable
fun BattleOpinionBox(
    opinion: String?,
    name: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(RadiusTokens.default))
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDisabled,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
            .background(PickeTheme.colors.surfaceBeigeSubtle)
            .padding(SpacingTokens.s8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileImage(
            imageUrl = imageUrl,
            size = ComponentNumberTokens.avatarMd,
            kind = ProfileImageKind.PHILOSOPHER
        )

        Spacer(modifier = Modifier.width(SpacingTokens.s4))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = opinion ?: stringResource(Res.string.missing_value),
                color = PickeTheme.colors.textSubtle,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.captionLgMedium
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s2))
            Text(
                text = name ?: stringResource(Res.string.missing_value),
                color = PickeTheme.colors.textMuted,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.captionSmSemiBold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BattleOpinionBoxPreview() {
    PickeTheme {
        BattleOpinionBox(
            opinion = "자유가 먼저다",
            name = "칸트",
            imageUrl = null
        )
    }
}