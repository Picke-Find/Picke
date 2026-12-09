package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_search
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun PickeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    minHeight: Dp,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isError: Boolean = false,
    leadingIcon: DrawableResource? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = SpacingTokens.s8,
        vertical = SpacingTokens.s8
    )
) {
    val textColor = PickeTheme.colors.textDefault
    val placeholderColor = PickeTheme.colors.inputTextfieldTextDefault
    val backgroundColor = PickeTheme.colors.inputTextfieldBackgroundDefault
    val borderColor = if (isError) {
        PickeTheme.colors.borderErrorDefault
    } else {
        PickeTheme.colors.inputTextfieldBorderDefault
    }

    val shape = RoundedCornerShape(RadiusTokens.default)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .background(backgroundColor, shape)
            .border(ComponentNumberTokens.borderWidthRegular, borderColor, shape)
            .padding(contentPadding),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    painter = painterResource(leadingIcon),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconMd),
                    tint = textColor
                )
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = textStyle.copy(color = textColor),
                keyboardOptions = keyboardOptions,
                singleLine = true,
                cursorBrush = SolidColor(textColor)
            ) { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = placeholderColor,
                        style = textStyle
                    )
                }

                innerTextField()
            }
        }
    }
}

@Preview(name = "빈 입력", showBackground = true)
@Composable
private fun PickeTextFieldPreview() {
    PickeTheme {
        PickeTextField(
            value = "",
            onValueChange = {},
            minHeight = ComponentNumberTokens.inputTextfieldHeight,
            textStyle = PickeTheme.typography.bodyLgMedium,
            placeholder = "전달 받은 코드를 입력해주세요"
        )
    }
}

@Preview(name = "입력됨", showBackground = true)
@Composable
private fun PickeTextFieldFilledPreview() {
    PickeTheme {
        PickeTextField(
            value = "PICKE-1234-ABCD",
            onValueChange = {},
            minHeight = ComponentNumberTokens.inputTextfieldHeight,
            textStyle = PickeTheme.typography.bodyLgMedium
        )
    }
}

@Preview(name = "앞 아이콘", showBackground = true)
@Composable
private fun PickeTextFieldLeadingIconPreview() {
    PickeTheme {
        PickeTextField(
            value = "",
            onValueChange = {},
            minHeight = ComponentNumberTokens.inputTextfieldHeight,
            textStyle = PickeTheme.typography.bodyXsMedium,
            placeholder = "이름을 입력해주세요.",
            leadingIcon = Res.drawable.ic_search
        )
    }
}