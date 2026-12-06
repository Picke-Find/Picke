package com.picke.presentation.ui.component.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object PickeSingleActionDialogDimens {
    val bodyButtonVerticalPadding = 17.dp
}

enum class PickeSingleActionDialogStyle {
    HEADING,
    BODY
}

private class PickeSingleActionDialogAppearance(
    val backgroundColor: Color,
    val border: BorderStroke?,
    val messagePadding: PaddingValues,
    val messageStyle: TextStyle,
    val buttonPadding: PaddingValues,
    val buttonBackgroundColor: Color,
    val buttonTextColor: Color,
    val buttonTextStyle: TextStyle
)

@Composable
fun PickeSingleActionDialog(
    message: String,
    buttonText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    style: PickeSingleActionDialogStyle = PickeSingleActionDialogStyle.HEADING,
    subMessage: String? = null
) {
    val appearance = style.appearance()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(RadiusTokens.default),
            color = appearance.backgroundColor,
            border = appearance.border
        ) {
            Column {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(appearance.messagePadding),
                    verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = message,
                        color = PickeTheme.colors.colorTextBasic,
                        textAlign = TextAlign.Center,
                        style = appearance.messageStyle
                    )

                    subMessage?.let {
                        Text(
                            text = it,
                            color = PickeTheme.colors.colorTextBasic,
                            textAlign = TextAlign.Center,
                            style = PickeTheme.typography.bodyXsRegular
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(appearance.buttonBackgroundColor)
                        .clickable(onClick = onConfirm)
                        .padding(appearance.buttonPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = buttonText,
                        color = appearance.buttonTextColor,
                        style = appearance.buttonTextStyle
                    )
                }
            }
        }
    }
}

@Composable
private fun PickeSingleActionDialogStyle.appearance(): PickeSingleActionDialogAppearance =
    when (this) {
        PickeSingleActionDialogStyle.HEADING -> {
            PickeSingleActionDialogAppearance(
                backgroundColor = PickeTheme.colors.beige400,
                border = null,
                messagePadding = PaddingValues(
                    start = SpacingTokens.s20,
                    top = SpacingTokens.s32,
                    end = SpacingTokens.s20,
                    bottom = SpacingTokens.s24
                ),
                messageStyle = PickeTheme.typography.headingSm,
                buttonPadding = PaddingValues(vertical = SpacingTokens.s16),
                buttonBackgroundColor = PickeTheme.colors.primary500,
                buttonTextColor = PickeTheme.colors.beige50,
                buttonTextStyle = PickeTheme.typography.bodySmSemiBold
            )
        }

        PickeSingleActionDialogStyle.BODY -> {
            PickeSingleActionDialogAppearance(
                backgroundColor = PickeTheme.colors.beige500,
                border = BorderStroke(
                    width = ComponentNumberTokens.borderWidthMedium,
                    color = PickeTheme.colors.colorBorderPrimary
                ),
                messagePadding = PaddingValues(
                    start = SpacingTokens.s20,
                    top = SpacingTokens.s20,
                    end = SpacingTokens.s20,
                    bottom = SpacingTokens.s16
                ),
                messageStyle = PickeTheme.typography.bodySmMedium,
                buttonPadding = PaddingValues(
                    horizontal = SpacingTokens.s12,
                    vertical = PickeSingleActionDialogDimens.bodyButtonVerticalPadding
                ),
                buttonBackgroundColor = PickeTheme.colors.colorButtonPrimaryFill,
                buttonTextColor = PickeTheme.colors.colorTextInverse,
                buttonTextStyle = PickeTheme.typography.bodySmMedium
            )
        }
    }

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PickeSingleActionDialogPreview() {
    PickeTheme {
        PickeSingleActionDialog(
            message = "컨텐츠를 시청하기 위한 포인트가 부족해요!",
            buttonText = "무료충전 하러 가기",
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "보조 문구", showBackground = true, showSystemUi = true)
@Composable
private fun PickeSingleActionDialogSubMessagePreview() {
    PickeTheme {
        PickeSingleActionDialog(
            message = "배틀 주제를 제안하기 위한\n포인트가 부족해요!",
            buttonText = "배틀 주제 구경하러 가기",
            onConfirm = {},
            onDismiss = {},
            subMessage = "매일 출석체크만 해도 5P를 받을 수 있어요!"
        )
    }
}

@Preview(name = "본문", showBackground = true, showSystemUi = true)
@Composable
private fun PickeSingleActionDialogBodyPreview() {
    PickeTheme {
        PickeSingleActionDialog(
            message = "코드 번호를 다시 확인해주세요!",
            buttonText = "확인",
            onConfirm = {},
            onDismiss = {},
            style = PickeSingleActionDialogStyle.BODY
        )
    }
}