package com.picke.presentation.ui.classroom.classcreate.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.classroom.classcreate.component.ClassSettingToggle
import com.picke.presentation.ui.classroom.component.ClassBattleCard
import com.picke.presentation.ui.classroom.component.ClassDeadlineField
import com.picke.presentation.ui.classroom.component.ClassSettingErrorText
import com.picke.presentation.ui.classroom.component.ClassTitledBlock
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.component.PickeTextField
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_setting_comment_required
import com.picke.resources.class_setting_comment_required_description
import com.picke.resources.class_setting_deadline_description
import com.picke.resources.class_setting_deadline_label
import com.picke.resources.class_setting_deadline_range_error
import com.picke.resources.class_setting_name_blank_error
import com.picke.resources.class_setting_name_label
import com.picke.resources.class_setting_name_placeholder
import com.picke.resources.class_setting_operator_join
import com.picke.resources.class_setting_operator_join_description
import com.picke.resources.class_setting_selected_battle
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.stringResource

private object ClassCreateSettingStepDimens {
    val deadlineToggleWidth = 40.dp
    val deadlineToggleHeight = 22.dp
}

@Composable
internal fun ClassCreateSettingStep(
    className: String,
    onClassNameChange: (String) -> Unit,
    isClassNameInvalid: Boolean,
    isDeadlineEnabled: Boolean,
    onDeadlineToggle: (Boolean) -> Unit,
    deadline: LocalDateTime,
    onDeadlineClick: () -> Unit,
    isDeadlineOutOfRange: Boolean,
    selectedBattle: ClassBattleUiModel?,
    isCommentRequired: Boolean,
    onCommentRequiredToggle: (Boolean) -> Unit,
    isOperatorParticipating: Boolean,
    onOperatorParticipationToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)
    ) {
        ClassCreateNameSection(
            className = className,
            onClassNameChange = onClassNameChange,
            isClassNameInvalid = isClassNameInvalid
        )

        ClassCreateDeadlineSection(
            isDeadlineEnabled = isDeadlineEnabled,
            onDeadlineToggle = onDeadlineToggle,
            deadline = deadline,
            onDeadlineClick = onDeadlineClick,
            isDeadlineOutOfRange = isDeadlineOutOfRange
        )

        if (selectedBattle != null) {
            ClassTitledBlock(title = stringResource(Res.string.class_setting_selected_battle)) {
                ClassBattleCard(battle = selectedBattle)
            }
        }

        ClassCreateOptionSection(
            isCommentRequired = isCommentRequired,
            onCommentRequiredToggle = onCommentRequiredToggle,
            isOperatorParticipating = isOperatorParticipating,
            onOperatorParticipationToggle = onOperatorParticipationToggle
        )
    }
}

@Composable
private fun ClassCreateNameSection(
    className: String,
    onClassNameChange: (String) -> Unit,
    isClassNameInvalid: Boolean,
    modifier: Modifier = Modifier
) {
    ClassTitledBlock(
        title = stringResource(Res.string.class_setting_name_label),
        modifier = modifier,
        isRequired = true,
        contentSpacing = SpacingTokens.s8
    ) {
        Column {
            PickeTextField(
                value = className,
                onValueChange = onClassNameChange,
                minHeight = ComponentNumberTokens.inputTextfieldHeight,
                textStyle = PickeTheme.typography.bodyXsMedium,
                placeholder = stringResource(Res.string.class_setting_name_placeholder),
                isError = isClassNameInvalid
            )

            ClassSettingErrorText(
                text = stringResource(Res.string.class_setting_name_blank_error),
                isVisible = isClassNameInvalid
            )
        }
    }
}

@Composable
private fun ClassCreateDeadlineSection(
    isDeadlineEnabled: Boolean,
    onDeadlineToggle: (Boolean) -> Unit,
    deadline: LocalDateTime,
    onDeadlineClick: () -> Unit,
    isDeadlineOutOfRange: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        ClassSettingToggle(
            title = stringResource(Res.string.class_setting_deadline_label),
            description = stringResource(Res.string.class_setting_deadline_description),
            isChecked = isDeadlineEnabled,
            onCheckedChange = onDeadlineToggle,
            toggleWidth = ClassCreateSettingStepDimens.deadlineToggleWidth,
            toggleHeight = ClassCreateSettingStepDimens.deadlineToggleHeight
        )

        Column {
            ClassDeadlineField(
                deadline = deadline,
                isEnabled = isDeadlineEnabled,
                onClick = onDeadlineClick,
                isError = isDeadlineOutOfRange
            )

            ClassSettingErrorText(
                text = stringResource(Res.string.class_setting_deadline_range_error),
                isVisible = isDeadlineOutOfRange
            )
        }
    }
}

@Composable
private fun ClassCreateOptionSection(
    isCommentRequired: Boolean,
    onCommentRequiredToggle: (Boolean) -> Unit,
    isOperatorParticipating: Boolean,
    onOperatorParticipationToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        ClassSettingToggle(
            title = stringResource(Res.string.class_setting_comment_required),
            description = stringResource(Res.string.class_setting_comment_required_description),
            isChecked = isCommentRequired,
            onCheckedChange = onCommentRequiredToggle
        )
        ClassSettingToggle(
            title = stringResource(Res.string.class_setting_operator_join),
            description = stringResource(Res.string.class_setting_operator_join_description),
            isChecked = isOperatorParticipating,
            onCheckedChange = onOperatorParticipationToggle
        )
    }
}

@Preview(name = "입력 전", showBackground = true)
@Composable
private fun ClassCreateSettingStepPreview() {
    PickeTheme {
        ClassCreateSettingStep(
            className = "",
            onClassNameChange = {},
            isClassNameInvalid = false,
            isDeadlineEnabled = true,
            onDeadlineToggle = {},
            deadline = DummyData.dummyClassDeadline,
            onDeadlineClick = {},
            isDeadlineOutOfRange = false,
            selectedBattle = DummyData.dummyClassBattles.first(),
            isCommentRequired = false,
            onCommentRequiredToggle = {},
            isOperatorParticipating = false,
            onOperatorParticipationToggle = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}

@Preview(name = "마감일 끔", showBackground = true)
@Composable
private fun ClassCreateSettingStepDeadlineOffPreview() {
    PickeTheme {
        ClassCreateSettingStep(
            className = "2학년 3반 1학기 토론",
            onClassNameChange = {},
            isClassNameInvalid = false,
            isDeadlineEnabled = false,
            onDeadlineToggle = {},
            deadline = DummyData.dummyClassDeadline,
            onDeadlineClick = {},
            isDeadlineOutOfRange = false,
            selectedBattle = DummyData.dummyClassBattles.first(),
            isCommentRequired = true,
            onCommentRequiredToggle = {},
            isOperatorParticipating = true,
            onOperatorParticipationToggle = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}

@Preview(name = "입력 오류", showBackground = true)
@Composable
private fun ClassCreateSettingStepErrorPreview() {
    PickeTheme {
        ClassCreateSettingStep(
            className = " ",
            onClassNameChange = {},
            isClassNameInvalid = true,
            isDeadlineEnabled = true,
            onDeadlineToggle = {},
            deadline = DummyData.dummyClassDeadline,
            onDeadlineClick = {},
            isDeadlineOutOfRange = true,
            selectedBattle = DummyData.dummyClassBattles.first(),
            isCommentRequired = false,
            onCommentRequiredToggle = {},
            isOperatorParticipating = false,
            onOperatorParticipationToggle = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}