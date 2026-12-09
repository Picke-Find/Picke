package com.picke.presentation.ui.component.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.dialog_confirm
import com.picke.resources.dialog_dismiss
import org.jetbrains.compose.resources.stringResource

private object PickeConfirmDialogDimens {
    val headingCornerRadius = 6.dp
    val bodyButtonVerticalPadding = 17.dp
    val titleMessageSpacing = 10.dp
}

enum class PickeConfirmDialogStyle {
    HEADING,
    BODY,
    BODY_PRIMARY
}

private class PickeConfirmDialogAppearance(
    val cornerRadius: Dp,
    val borderColor: Color,
    val contentTopPadding: Dp,
    val contentSpacing: Dp,
    val messageColor: Color,
    val messageAlign: TextAlign,
    val messageStyle: TextStyle,
    val buttonPadding: PaddingValues,
    val confirmBackgroundColor: Color,
    val confirmTextColor: Color,
    val dismissBackgroundColor: Color,
    val dismissTextColor: Color
)

@Composable
fun PickeConfirmDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    confirmText: String = stringResource(Res.string.dialog_confirm),
    dismissText: String = stringResource(Res.string.dialog_dismiss),
    style: PickeConfirmDialogStyle = PickeConfirmDialogStyle.BODY,
    onDismissRequest: () -> Unit = onDismiss
) {
    val appearance = style.appearance()

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(appearance.cornerRadius),
            color = PickeTheme.colors.beige500,
            border = BorderStroke(ComponentNumberTokens.borderWidthMedium, appearance.borderColor)
        ) {
            Column(
                modifier = Modifier.padding(top = appearance.contentTopPadding),
                verticalArrangement = Arrangement.spacedBy(appearance.contentSpacing)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingTokens.s20),
                    verticalArrangement = Arrangement.spacedBy(
                        PickeConfirmDialogDimens.titleMessageSpacing
                    )
                ) {
                    if (title != null) {
                        Text(
                            text = title,
                            modifier = Modifier.fillMaxWidth(),
                            color = appearance.messageColor,
                            textAlign = appearance.messageAlign,
                            style = PickeTheme.typography.bodyLgBold
                        )
                    }

                    Text(
                        text = message,
                        modifier = Modifier.fillMaxWidth(),
                        color = appearance.messageColor,
                        textAlign = appearance.messageAlign,
                        style = appearance.messageStyle
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(appearance.confirmBackgroundColor)
                            .clickable(onClick = onConfirm)
                            .padding(appearance.buttonPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = confirmText,
                            color = appearance.confirmTextColor,
                            style = PickeTheme.typography.bodySmMedium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(appearance.dismissBackgroundColor)
                            .clickable(onClick = onDismiss)
                            .padding(appearance.buttonPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dismissText,
                            color = appearance.dismissTextColor,
                            style = PickeTheme.typography.bodySmMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickeConfirmDialogStyle.appearance(): PickeConfirmDialogAppearance = when (this) {
    PickeConfirmDialogStyle.HEADING -> {
        PickeConfirmDialogAppearance(
            cornerRadius = PickeConfirmDialogDimens.headingCornerRadius,
            borderColor = PickeTheme.colors.primary500,
            contentTopPadding = SpacingTokens.s24,
            contentSpacing = SpacingTokens.s20,
            messageColor = PickeTheme.colors.primary800,
            messageAlign = TextAlign.Start,
            messageStyle = PickeTheme.typography.headingSm,
            buttonPadding = PaddingValues(SpacingTokens.s12),
            confirmBackgroundColor = PickeTheme.colors.secondary50,
            confirmTextColor = PickeTheme.colors.primary500,
            dismissBackgroundColor = PickeTheme.colors.primary500,
            dismissTextColor = PickeTheme.colors.secondary50
        )
    }

    PickeConfirmDialogStyle.BODY -> {
        PickeConfirmDialogAppearance(
            cornerRadius = RadiusTokens.default,
            borderColor = PickeTheme.colors.colorBorderPrimary,
            contentTopPadding = SpacingTokens.s20,
            contentSpacing = SpacingTokens.s16,
            messageColor = PickeTheme.colors.colorTextBasic,
            messageAlign = TextAlign.Center,
            messageStyle = PickeTheme.typography.bodySmMedium,
            buttonPadding = PaddingValues(
                horizontal = SpacingTokens.s12,
                vertical = PickeConfirmDialogDimens.bodyButtonVerticalPadding
            ),
            confirmBackgroundColor = PickeTheme.colors.colorSurfacePrimaryLight,
            confirmTextColor = PickeTheme.colors.colorTextPrimary,
            dismissBackgroundColor = PickeTheme.colors.colorButtonPrimaryFill,
            dismissTextColor = PickeTheme.colors.colorTextInverse
        )
    }

    PickeConfirmDialogStyle.BODY_PRIMARY -> {
        PickeConfirmDialogAppearance(
            cornerRadius = RadiusTokens.default,
            borderColor = PickeTheme.colors.primary500,
            contentTopPadding = SpacingTokens.s20,
            contentSpacing = SpacingTokens.s16,
            messageColor = PickeTheme.colors.primary800,
            messageAlign = TextAlign.Center,
            messageStyle = PickeTheme.typography.bodySmMedium,
            buttonPadding = PaddingValues(
                horizontal = SpacingTokens.s12,
                vertical = PickeConfirmDialogDimens.bodyButtonVerticalPadding
            ),
            confirmBackgroundColor = PickeTheme.colors.secondary50,
            confirmTextColor = PickeTheme.colors.primary800,
            dismissBackgroundColor = PickeTheme.colors.primary500,
            dismissTextColor = PickeTheme.colors.secondary50
        )
    }
}

@Preview(name = "헤딩 스타일", showBackground = true, showSystemUi = true)
@Composable
private fun PickeConfirmDialogPreview() {
    PickeTheme {
        PickeConfirmDialog(
            message = "이미 투표까지 완료한 배틀입니다.\n다시 배틀에 참여하시겠습니까?",
            onConfirm = {},
            onDismiss = {},
            confirmText = "다시 듣기",
            dismissText = "댓글 보러가기",
            style = PickeConfirmDialogStyle.HEADING
        )
    }
}

@Preview(name = "본문 스타일", showBackground = true, showSystemUi = true)
@Composable
private fun PickeConfirmDialogBodyPreview() {
    PickeTheme {
        PickeConfirmDialog(
            message = "로그아웃 시 원활한 이용이 어려울 수 있습니다.\n그럼에도 로그아웃하시겠습니까?",
            onConfirm = {},
            onDismiss = {},
            confirmText = "네, 로그아웃합니다",
            dismissText = "그대로 있을게요"
        )
    }
}

@Preview(name = "본문 강조 스타일, 제목 있음", showBackground = true, showSystemUi = true)
@Composable
private fun PickeConfirmDialogBodyPrimaryPreview() {
    PickeTheme {
        PickeConfirmDialog(
            message = "-30P를 사용해 원하는 주제를 제안하고,\n채택되면 +100P를 돌려받아요.",
            onConfirm = {},
            onDismiss = {},
            title = "나만의 배틀을 제안해주세요",
            confirmText = "뒤로가기",
            dismissText = "제안하기",
            style = PickeConfirmDialogStyle.BODY_PRIMARY
        )
    }
}