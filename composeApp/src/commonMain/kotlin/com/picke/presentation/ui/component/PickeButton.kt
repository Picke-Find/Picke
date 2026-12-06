package com.picke.presentation.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_share
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun PickeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = PickeTheme.colors.colorButtonPrimaryFill,
    disabledBackgroundColor: Color = PickeTheme.colors.buttonPrimaryBackgroundDisabled,
    textColor: Color = PickeTheme.colors.buttonPrimaryTextDefault,
    disabledTextColor: Color = textColor,
    minHeight: Dp = ComponentNumberTokens.buttonPrimaryLargeHeight,
    textStyle: TextStyle = PickeTheme.typography.bodyLgBold,
    trailingIcon: DrawableResource? = null
) {
    val contentColor = if (enabled) textColor else disabledTextColor

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        enabled = enabled,
        shape = RoundedCornerShape(RadiusTokens.default),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            disabledContainerColor = disabledBackgroundColor
        ),
        contentPadding = PaddingValues(
            horizontal = ComponentNumberTokens.paddingButtonPrimaryLargeHorizontal,
            vertical = ComponentNumberTokens.paddingButtonPrimaryLargeVertical
        )
    ) {
        Text(
            text = text,
            color = contentColor,
            style = textStyle
        )

        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(SpacingTokens.s8))
            Icon(
                painter = painterResource(trailingIcon),
                contentDescription = null,
                modifier = Modifier.size(ComponentNumberTokens.iconLg),
                tint = contentColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeButtonPreview() {
    PickeTheme {
        PickeButton(
            text = "새 클래스 만들기",
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeButtonTrailingIconPreview() {
    PickeTheme {
        PickeButton(
            text = "공유하기",
            onClick = {},
            trailingIcon = Res.drawable.ic_share
        )
    }
}