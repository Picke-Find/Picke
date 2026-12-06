package com.picke.presentation.ui.my.battleproposal.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.battle_proposal_description_count
import org.jetbrains.compose.resources.stringResource

private object BattleProposalDescriptionFieldDimens {
    val inputMinHeight = 92.dp
}

@Composable
fun BattleProposalDescriptionField(
    textFieldState: TextFieldState,
    placeholder: String,
    maxLength: Int,
    modifier: Modifier = Modifier
) {
    val textColor = PickeTheme.colors.textDefault
    val textStyle = PickeTheme.typography.bodyXsMedium
    val shape = RoundedCornerShape(RadiusTokens.default)
    val inputTransformation = remember(maxLength) { InputTransformation.maxLength(maxLength) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = BattleProposalDescriptionFieldDimens.inputMinHeight)
                .background(PickeTheme.colors.inputTextfieldBackgroundDefault, shape)
                .border(
                    width = ComponentNumberTokens.borderWidthRegular,
                    color = PickeTheme.colors.inputTextfieldBorderDefault,
                    shape = shape
                )
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12)
        ) {
            if (textFieldState.text.isEmpty()) {
                Text(
                    text = placeholder,
                    color = PickeTheme.colors.inputTextfieldTextDefault,
                    style = textStyle
                )
            }

            BasicTextField(
                state = textFieldState,
                modifier = Modifier.fillMaxWidth(),
                inputTransformation = inputTransformation,
                textStyle = textStyle.copy(color = textColor),
                cursorBrush = SolidColor(textColor)
            )
        }

        Text(
            text = stringResource(
                Res.string.battle_proposal_description_count,
                textFieldState.text.length,
                maxLength
            ),
            color = PickeTheme.colors.colorTextMuted,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BattleProposalDescriptionFieldPreview() {
    PickeTheme {
        BattleProposalDescriptionField(
            textFieldState = rememberTextFieldState(),
            placeholder = "이 주제를 제안하는 이유나 배경을 자유롭게 써주세요",
            maxLength = 200
        )
    }
}

@Preview(name = "입력함", showBackground = true)
@Composable
private fun BattleProposalDescriptionFieldFilledPreview() {
    PickeTheme {
        BattleProposalDescriptionField(
            textFieldState = rememberTextFieldState("철학자는 왜 질문을 멈추지 않을까요?"),
            placeholder = "이 주제를 제안하는 이유나 배경을 자유롭게 써주세요",
            maxLength = 200
        )
    }
}