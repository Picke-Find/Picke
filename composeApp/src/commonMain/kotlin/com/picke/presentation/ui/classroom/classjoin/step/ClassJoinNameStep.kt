package com.picke.presentation.ui.classroom.classjoin.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiState
import com.picke.presentation.ui.component.PickeTextField
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_join_name_count
import com.picke.resources.class_join_name_duplicated
import com.picke.resources.class_name_sheet_title
import org.jetbrains.compose.resources.stringResource

private object ClassJoinNameStepDimens {
    val nameFieldMinHeight = 52.dp
}

@Composable
internal fun ClassJoinNameStep(
    name: String,
    onNameChange: (String) -> Unit,
    isNameDuplicated: Boolean,
    modifier: Modifier = Modifier
) {
    val errorText = if (isNameDuplicated) {
        stringResource(Res.string.class_join_name_duplicated)
    } else {
        ""
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        PickeTextField(
            value = name,
            onValueChange = onNameChange,
            minHeight = ClassJoinNameStepDimens.nameFieldMinHeight,
            textStyle = PickeTheme.typography.bodyXsMedium,
            placeholder = stringResource(Res.string.class_name_sheet_title),
            isError = isNameDuplicated,
            contentPadding = PaddingValues(
                horizontal = SpacingTokens.s12,
                vertical = SpacingTokens.s8
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = errorText,
                modifier = Modifier.weight(1f),
                color = PickeTheme.colors.textError,
                style = PickeTheme.typography.captionLgMedium
            )
            Text(
                text = stringResource(
                    Res.string.class_join_name_count,
                    name.length,
                    ClassJoinUiState.NAME_MAX_LENGTH
                ),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.captionLgMedium
            )
        }
    }
}

@Preview(name = "입력 중", showBackground = true)
@Composable
private fun ClassJoinNameStepPreview() {
    PickeTheme {
        ClassJoinNameStep(
            name = "권동현",
            onNameChange = {},
            isNameDuplicated = false
        )
    }
}

@Preview(name = "이름 중복", showBackground = true)
@Composable
private fun ClassJoinNameStepDuplicatedPreview() {
    PickeTheme {
        ClassJoinNameStep(
            name = "권동현",
            onNameChange = {},
            isNameDuplicated = true
        )
    }
}