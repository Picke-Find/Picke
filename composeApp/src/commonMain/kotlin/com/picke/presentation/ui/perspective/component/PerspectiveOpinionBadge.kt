package com.picke.presentation.ui.perspective.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.comment_opinion_changed
import com.picke.resources.comment_opinion_same
import com.picke.resources.ic_think
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object PerspectiveOpinionBadgeDimens {
    val minHeight = 20.dp
}

@Composable
fun PerspectiveOpinionBadge(
    opinionChanged: Boolean,
    modifier: Modifier = Modifier
) {
    val contentColor = PickeTheme.colors.colorTextPrimary

    val textRes =
        if (opinionChanged) Res.string.comment_opinion_changed else Res.string.comment_opinion_same

    Row(
        modifier = modifier
            .heightIn(min = PerspectiveOpinionBadgeDimens.minHeight)
            .background(
                color = PickeTheme.colors.colorElementPrimaryLighter,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
            .padding(horizontal = SpacingTokens.s4),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_think),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = contentColor
        )
        Text(
            text = stringResource(textRes),
            color = contentColor,
            style = PickeTheme.typography.bodyXxsSemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PerspectiveOpinionBadgePreview() {
    PickeTheme {
        PerspectiveOpinionBadge(opinionChanged = true)
    }
}