package com.picke.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.logo_login_kakao
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private object PickeButtonDimens {
    val minHeight = 48.dp
    val iconSize = 22.dp
}

enum class PickeButtonIconAlignment {
    INLINE,
    START
}

@Composable
fun PickeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = PickeTheme.colors.buttonPrimaryBackgroundDefault,
    disabledBackgroundColor: Color = PickeTheme.colors.buttonPrimaryBackgroundDisabled,
    textColor: Color = PickeTheme.colors.buttonPrimaryTextDefault,
    disabledTextColor: Color = textColor,
    iconRes: DrawableResource? = null,
    iconAlignment: PickeButtonIconAlignment = PickeButtonIconAlignment.INLINE,
    minHeight: Dp = PickeButtonDimens.minHeight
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
        contentPadding = when (iconAlignment) {
            PickeButtonIconAlignment.INLINE -> ButtonDefaults.ContentPadding
            PickeButtonIconAlignment.START -> PaddingValues(horizontal = SpacingTokens.s12)
        }
    ) {
        when (iconAlignment) {
            PickeButtonIconAlignment.INLINE -> {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (iconRes != null) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(PickeButtonDimens.iconSize),
                            tint = Color.Unspecified
                        )
                        Spacer(modifier = Modifier.width(SpacingTokens.s2))
                    }
                    PickeButtonText(text = text, color = contentColor)
                }
            }

            PickeButtonIconAlignment.START -> {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (iconRes != null) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(ComponentNumberTokens.iconLg),
                            tint = Color.Unspecified
                        )
                    }
                    PickeButtonText(
                        text = text,
                        color = contentColor,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun PickeButtonText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = PickeTheme.typography.bodySmSemiBold
    )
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

@Preview(name = "아이콘 왼쪽 고정", showBackground = true)
@Composable
private fun PickeButtonIconStartPreview() {
    PickeTheme {
        PickeButton(
            text = "카카오로 로그인",
            onClick = {},
            iconRes = Res.drawable.logo_login_kakao,
            iconAlignment = PickeButtonIconAlignment.START
        )
    }
}