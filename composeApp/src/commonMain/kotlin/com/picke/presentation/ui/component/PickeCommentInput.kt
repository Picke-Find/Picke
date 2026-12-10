package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.comment_submit
import com.picke.resources.ic_send
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val INPUT_MAX_LINES = 3

private object PickeCommentInputDimens {
    val shadowElevation = 12.dp
    val inputMinHeight = 52.dp
    val sendButtonSize = 40.dp
}

@Composable
fun PickeCommentInput(
    textFieldState: TextFieldState,
    hintText: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    editingId: Long? = null,
    enabled: Boolean = true,
    isSubmitEnabled: Boolean = true,
    maxLength: Int? = null,
    errorText: String? = null
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val focusRequester = remember { FocusRequester() }
    val inputTransformation = remember(maxLength) {
        maxLength?.let { InputTransformation.maxLength(it) }
    }

    val inputShape = RoundedCornerShape(RadiusTokens.default)
    val sendButtonColor = if (isSubmitEnabled) {
        PickeTheme.colors.buttonIconBackgroundDefault
    } else {
        PickeTheme.colors.buttonIconBackgroundDisabled
    }

    LaunchedEffect(editingId) {
        if (editingId != null) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .imePadding(),
        color = PickeTheme.colors.colorElementBeige,
        shadowElevation = PickeCommentInputDimens.shadowElevation
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeigeDark
            )

            Column(
                modifier = Modifier.padding(SpacingTokens.s16),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
            ) {
                if (errorText != null) {
                    Text(
                        text = errorText,
                        color = PickeTheme.colors.errorDefault,
                        style = PickeTheme.typography.captionLgRegular
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = PickeCommentInputDimens.inputMinHeight)
                            .background(
                                PickeTheme.colors.inputTextfieldBackgroundDefault,
                                inputShape
                            )
                            .border(
                                width = ComponentNumberTokens.borderWidthRegular,
                                color = PickeTheme.colors.inputTextfieldBorderDefault,
                                shape = inputShape
                            )
                            .padding(horizontal = SpacingTokens.s12, vertical = SpacingTokens.s12),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (textFieldState.text.isEmpty()) {
                            Text(
                                text = hintText,
                                color = PickeTheme.colors.textMuted,
                                style = PickeTheme.typography.bodyXsMedium
                            )
                        }

                        BasicTextField(
                            state = textFieldState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            enabled = enabled,
                            inputTransformation = inputTransformation,
                            textStyle = PickeTheme.typography.bodyXsMedium.copy(color = PickeTheme.colors.textDefault),
                            lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = INPUT_MAX_LINES)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(bottom = SpacingTokens.s6)
                            .size(PickeCommentInputDimens.sendButtonSize)
                            .clip(CircleShape)
                            .background(sendButtonColor)
                            .clickable(enabled = isSubmitEnabled, onClick = onSubmit),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_send),
                            contentDescription = stringResource(Res.string.comment_submit),
                            modifier = Modifier.size(ComponentNumberTokens.iconLg),
                            tint = PickeTheme.colors.iconGrayInverse
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeCommentInputPreview() {
    PickeTheme {
        PickeCommentInput(
            textFieldState = rememberTextFieldState(),
            hintText = "내용을 입력하세요",
            onSubmit = {}
        )
    }
}