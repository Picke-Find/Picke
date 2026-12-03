package com.picke.presentation.ui.my.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.my.model.MyPhilosopherUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_arrow_right_a
import com.picke.resources.img_lock
import com.picke.resources.my_menu_philosopher
import com.picke.resources.my_philosopher_locked
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PhilosopherTypeCard(
    philosopher: MyPhilosopherUiModel?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.colorSurfaceBeigeDark)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(SpacingTokens.s16),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileImage(
            imageUrl = philosopher?.imageUrl,
            size = ComponentNumberTokens.avatarMd,
            kind = if (philosopher == null) ProfileImageKind.LOCKED else ProfileImageKind.PHILOSOPHER,
            defaultImageRes = Res.drawable.img_lock
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
        ) {
            Text(
                text = stringResource(Res.string.my_menu_philosopher),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.captionMdMedium
            )
            Text(
                text = philosopher?.philosopherLabel
                    ?: stringResource(Res.string.my_philosopher_locked),
                color = PickeTheme.colors.colorTextBasic,
                style = PickeTheme.typography.bodySmSemiBold
            )
        }

        Icon(
            painter = painterResource(Res.drawable.ic_arrow_right_a),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = PickeTheme.colors.textDefault
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeCardPreview() {
    PickeTheme {
        Column(
            modifier = Modifier.padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            PhilosopherTypeCard(
                philosopher = null,
                onClick = {}
            )
            PhilosopherTypeCard(
                philosopher = MyPhilosopherUiModel(
                    philosopherLabel = "칸트형",
                    imageUrl = ""
                ),
                onClick = {}
            )
        }
    }
}