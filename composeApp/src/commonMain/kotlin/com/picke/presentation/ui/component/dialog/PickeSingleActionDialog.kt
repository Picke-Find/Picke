package com.picke.presentation.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

@Composable
fun PickeSingleActionDialog(
    message: String,
    buttonText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(RadiusTokens.default),
            color = PickeTheme.colors.beige400
        ) {
            Column {
                Text(
                    text = message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = SpacingTokens.s20,
                            top = SpacingTokens.s32,
                            end = SpacingTokens.s20,
                            bottom = SpacingTokens.s24
                        ),
                    color = PickeTheme.colors.colorTextBasic,
                    textAlign = TextAlign.Center,
                    style = PickeTheme.typography.headingSm
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PickeTheme.colors.primary500)
                        .clickable(onClick = onConfirm)
                        .padding(vertical = SpacingTokens.s16),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = buttonText,
                        color = PickeTheme.colors.beige50,
                        style = PickeTheme.typography.bodySmSemiBold
                    )
                }
            }
        }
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