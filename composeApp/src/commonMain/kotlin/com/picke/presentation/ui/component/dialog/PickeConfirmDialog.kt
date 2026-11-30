package com.picke.presentation.ui.component.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.dialog_confirm
import com.picke.resources.dialog_dismiss
import org.jetbrains.compose.resources.stringResource

private object PickeConfirmDialogDimens {
    val cornerRadius = 6.dp
}

@Composable
fun PickeConfirmDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = stringResource(Res.string.dialog_confirm),
    dismissText: String = stringResource(Res.string.dialog_dismiss),
    onDismissRequest: () -> Unit = onDismiss
) {
    val pointColor = PickeTheme.colors.primary500
    val buttonLightColor = PickeTheme.colors.secondary50

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(PickeConfirmDialogDimens.cornerRadius),
            color = PickeTheme.colors.beige500,
            border = BorderStroke(ComponentNumberTokens.borderWidthMedium, pointColor)
        ) {
            Column(
                modifier = Modifier.padding(top = SpacingTokens.s24),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
            ) {
                Text(
                    text = message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingTokens.s20),
                    color = PickeTheme.colors.primary800,
                    style = PickeTheme.typography.headingSm
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(buttonLightColor)
                            .clickable(onClick = onConfirm)
                            .padding(SpacingTokens.s12),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = confirmText,
                            color = pointColor,
                            style = PickeTheme.typography.bodySmMedium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(pointColor)
                            .clickable(onClick = onDismiss)
                            .padding(SpacingTokens.s12),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dismissText,
                            color = buttonLightColor,
                            style = PickeTheme.typography.bodySmMedium
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PickeConfirmDialogPreview() {
    PickeTheme {
        PickeConfirmDialog(
            message = "이미 투표까지 완료한 배틀입니다.\n다시 배틀에 참여하시겠습니까?",
            onConfirm = {},
            onDismiss = {},
            confirmText = "다시 듣기",
            dismissText = "댓글 보러가기"
        )
    }
}