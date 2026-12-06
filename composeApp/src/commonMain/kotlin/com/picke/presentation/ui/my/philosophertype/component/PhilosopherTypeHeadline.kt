package com.picke.presentation.ui.my.philosophertype.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.my_menu_philosopher
import org.jetbrains.compose.resources.stringResource

@Composable
fun PhilosopherTypeHeadline(
    label: String,
    name: String,
    nameColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = PickeTheme.colors.textPrimary,
            style = PickeTheme.typography.bodyXsSemiBold
        )
        Text(
            text = name,
            color = nameColor,
            style = PickeTheme.typography.headingXl
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeHeadlinePreview() {
    PickeTheme {
        PhilosopherTypeHeadline(
            label = stringResource(Res.string.my_menu_philosopher),
            name = "칸트형",
            nameColor = PickeTheme.colors.textSubtler,
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}