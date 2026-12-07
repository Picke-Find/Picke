package com.picke.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.empty_state_logo
import com.picke.resources.logo_picke
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object PickeEmptyStateDimens {
    val logoWidth = 160.dp
    val logoHeight = 120.dp
}

@Composable
fun PickeEmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            space = SpacingTokens.s16,
            alignment = Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(Res.drawable.logo_picke),
            contentDescription = stringResource(Res.string.empty_state_logo),
            modifier = Modifier.size(
                width = PickeEmptyStateDimens.logoWidth,
                height = PickeEmptyStateDimens.logoHeight
            ),
            tint = PickeTheme.colors.borderBeigeDefault
        )
        Text(
            text = message,
            color = PickeTheme.colors.beige800,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmRegular
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeEmptyStatePreview() {
    PickeTheme {
        PickeEmptyState(
            message = "아직 준비된 배틀이 없어요!",
            modifier = Modifier.fillMaxSize()
        )
    }
}