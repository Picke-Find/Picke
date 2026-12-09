package com.picke.presentation.ui.classroom.classcreate.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_info
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun ClassPillBadge(
    text: String,
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = PickeTheme.colors.textPrimary

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(RadiusTokens.max))
            .background(PickeTheme.colors.primary50)
            .clickable(onClick = onClick)
            .padding(
                horizontal = SpacingTokens.s8,
                vertical = SpacingTokens.s2
            ),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            color = textColor,
            style = PickeTheme.typography.captionLgBold
        )
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = textColor
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassPillBadgePreview() {
    PickeTheme {
        ClassPillBadge(
            text = "TTS 포함",
            icon = Res.drawable.ic_info,
            onClick = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}