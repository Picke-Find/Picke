package com.picke.presentation.ui.vote.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.vote_tag
import org.jetbrains.compose.resources.stringResource

@Composable
fun VoteTagChip(
    name: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(RadiusTokens.default),
        color = PickeTheme.colors.colorElementBeige
    ) {
        Text(
            text = stringResource(Res.string.vote_tag, name),
            modifier = Modifier.padding(
                horizontal = SpacingTokens.s4,
                vertical = SpacingTokens.s2
            ),
            color = PickeTheme.colors.colorTextPrimary,
            style = PickeTheme.typography.bodyXxsSemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VoteTagChipPreview() {
    PickeTheme {
        VoteTagChip(name = "철학")
    }
}