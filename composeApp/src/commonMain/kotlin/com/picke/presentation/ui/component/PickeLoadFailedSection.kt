package com.picke.presentation.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_warning
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PickeLoadFailedSection(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
            .padding(SpacingTokens.s16),
        horizontalArrangement = Arrangement.spacedBy(
            space = SpacingTokens.s8,
            alignment = Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_warning),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = PickeTheme.colors.textMuted
        )
        Text(
            text = stringResource(Res.string.toast_load_failed),
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.bodySmRegular
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeLoadFailedSectionPreview() {
    PickeTheme {
        PickeLoadFailedSection(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16)
        )
    }
}