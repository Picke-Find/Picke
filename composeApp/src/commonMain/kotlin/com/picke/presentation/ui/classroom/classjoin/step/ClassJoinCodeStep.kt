package com.picke.presentation.ui.classroom.classjoin.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.classroom.classjoin.component.ClassCodeBox
import com.picke.presentation.ui.classroom.classjoin.model.ClassCodeBoxState
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_join_code_empty
import org.jetbrains.compose.resources.stringResource

private object ClassJoinCodeStepDimens {
    val codeRowMaxWidth = 370.dp
}

@Composable
internal fun ClassJoinCodeStep(
    code: String,
    onCodeChange: (String) -> Unit,
    isCodeInvalid: Boolean,
    modifier: Modifier = Modifier
) {
    val emptyCodeChar = stringResource(Res.string.class_join_code_empty)

    BasicTextField(
        value = code,
        onValueChange = onCodeChange,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth()
            .widthIn(max = ClassJoinCodeStepDimens.codeRowMaxWidth),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done
        ),
        singleLine = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            repeat(ClassJoinUiState.CODE_LENGTH) { index ->
                ClassCodeBox(
                    char = code.getOrNull(index)?.toString() ?: emptyCodeChar,
                    state = codeBoxState(
                        index = index,
                        codeLength = code.length,
                        isCodeInvalid = isCodeInvalid
                    )
                )
            }
        }
    }
}

private fun codeBoxState(
    index: Int,
    codeLength: Int,
    isCodeInvalid: Boolean
): ClassCodeBoxState {
    val lastFilledIndex = codeLength - 1
    val activeIndex = lastFilledIndex.coerceAtLeast(0)
    return when {
        isCodeInvalid -> ClassCodeBoxState.ERROR
        index == activeIndex -> ClassCodeBoxState.ACTIVE
        index < codeLength -> ClassCodeBoxState.FILLED
        else -> ClassCodeBoxState.EMPTY
    }
}

@Preview(name = "입력 전", showBackground = true)
@Composable
private fun ClassJoinCodeStepEmptyPreview() {
    PickeTheme {
        ClassJoinCodeStep(
            code = "",
            onCodeChange = {},
            isCodeInvalid = false
        )
    }
}

@Preview(name = "입력 중", showBackground = true)
@Composable
private fun ClassJoinCodeStepPreview() {
    PickeTheme {
        ClassJoinCodeStep(
            code = DummyData.dummyClassCode,
            onCodeChange = {},
            isCodeInvalid = false
        )
    }
}

@Preview(name = "잘못된 코드", showBackground = true)
@Composable
private fun ClassJoinCodeStepInvalidPreview() {
    PickeTheme {
        ClassJoinCodeStep(
            code = DummyData.dummyClassCode,
            onCodeChange = {},
            isCodeInvalid = true
        )
    }
}