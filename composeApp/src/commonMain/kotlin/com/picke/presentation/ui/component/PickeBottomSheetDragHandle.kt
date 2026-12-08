package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object PickeBottomSheetDragHandleDimens {
    val width = 40.dp
}

@Composable
fun PickeBottomSheetDragHandle(
    modifier: Modifier = Modifier,
    color: Color = PickeTheme.colors.gray100
) {
    Box(
        modifier = modifier
            .size(
                width = PickeBottomSheetDragHandleDimens.width,
                height = SpacingTokens.s4
            )
            .background(
                color = color,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
    )
}

@Preview(showBackground = true)
@Composable
private fun PickeBottomSheetDragHandlePreview() {
    PickeTheme {
        PickeBottomSheetDragHandle()
    }
}