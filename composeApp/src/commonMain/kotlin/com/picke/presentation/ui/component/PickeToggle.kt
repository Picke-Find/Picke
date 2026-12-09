package com.picke.presentation.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

@Composable
fun PickeToggle(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = ComponentNumberTokens.toggleWidth,
    height: Dp = ComponentNumberTokens.toggleHeight
) {
    val thumbPaddings = SpacingTokens.s2 * 2
    val thumbTravel = width - ComponentNumberTokens.toggleThumbSize - thumbPaddings
    val targetTrackColor =
        if (isChecked) PickeTheme.colors.toggleTrackOn else PickeTheme.colors.toggleTrackOff
    val targetThumbOffset = if (isChecked) thumbTravel else 0.dp
    val trackColor by animateColorAsState(targetValue = targetTrackColor)
    val thumbOffset by animateDpAsState(targetValue = targetThumbOffset)

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(RadiusTokens.max))
            .background(trackColor)
            .toggleable(
                value = isChecked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(SpacingTokens.s2),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(ComponentNumberTokens.toggleThumbSize)
                .background(PickeTheme.colors.toggleThumbDefault, CircleShape)
        )
    }
}

@Preview(name = "켜짐·꺼짐", showBackground = true)
@Composable
private fun PickeTogglePreview() {
    PickeTheme {
        Row(
            modifier = Modifier.padding(SpacingTokens.s16),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
        ) {
            PickeToggle(
                isChecked = true,
                onCheckedChange = {}
            )
            PickeToggle(
                isChecked = false,
                onCheckedChange = {}
            )
        }
    }
}

@Preview(name = "동작", showBackground = true)
@Composable
private fun PickeToggleInteractivePreview() {
    var isChecked by remember { mutableStateOf(false) }

    PickeTheme {
        PickeToggle(
            isChecked = isChecked,
            onCheckedChange = { isChecked = it },
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}