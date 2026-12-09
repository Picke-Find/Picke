package com.picke.presentation.ui.classroom.classmember.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.component.ClassBottomSheet
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeTextField
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_name_sheet_edit
import com.picke.resources.class_name_sheet_edit_description
import com.picke.resources.class_name_sheet_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassNameSheet(
    isConfirmEnabled: Boolean,
    name: String,
    onNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClassBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        ClassNameSheetContent(
            isConfirmEnabled = isConfirmEnabled,
            name = name,
            onNameChange = onNameChange,
            onConfirm = onConfirm
        )
    }
}

@Composable
private fun ClassNameSheetContent(
    isConfirmEnabled: Boolean,
    name: String,
    onNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(
            start = SpacingTokens.s16,
            end = SpacingTokens.s16,
            bottom = SpacingTokens.s32
        ),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)) {
            Text(
                text = stringResource(Res.string.class_name_sheet_title),
                color = PickeTheme.colors.textDefault,
                style = PickeTheme.typography.headingXl
            )
            Text(
                text = stringResource(Res.string.class_name_sheet_edit_description),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.bodySmRegular
            )
        }

        PickeTextField(
            value = name,
            onValueChange = onNameChange,
            minHeight = ComponentNumberTokens.inputTextfieldHeight,
            textStyle = PickeTheme.typography.bodyXsMedium,
            placeholder = stringResource(Res.string.class_name_sheet_title),
            contentPadding = PaddingValues(
                horizontal = SpacingTokens.s12,
                vertical = SpacingTokens.s8
            )
        )

        PickeButton(
            text = stringResource(Res.string.class_name_sheet_edit),
            onClick = onConfirm,
            enabled = isConfirmEnabled
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassNameSheetContentPreview() {
    PickeTheme {
        Column(modifier = Modifier.background(PickeTheme.colors.colorBackgroundWhite)) {
            ClassNameSheetContent(
                isConfirmEnabled = true,
                name = "생각하는 올빼미",
                onNameChange = {},
                onConfirm = {}
            )
        }
    }
}