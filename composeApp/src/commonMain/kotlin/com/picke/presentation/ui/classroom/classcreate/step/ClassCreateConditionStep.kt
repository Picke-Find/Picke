package com.picke.presentation.ui.classroom.classcreate.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classcreate.component.ClassCategoryGrid
import com.picke.presentation.ui.classroom.classcreate.component.ClassLevelTab
import com.picke.presentation.ui.classroom.classcreate.model.ClassCategory
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateConditionUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassLevel
import com.picke.presentation.ui.classroom.component.ClassTitledBlock
import com.picke.presentation.ui.component.PickeTextField
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_create_category_label
import com.picke.resources.class_create_level_label
import com.picke.resources.class_create_topic_count
import com.picke.resources.class_create_topic_helper
import com.picke.resources.class_create_topic_label
import com.picke.resources.class_create_topic_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ClassCreateConditionStep(
    state: ClassCreateConditionUiState,
    isAiMethod: Boolean,
    onTopicChange: (String) -> Unit,
    onLevelSelect: (ClassLevel) -> Unit,
    onCategorySelect: (ClassCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val titleStyle = PickeTheme.typography.bodySmSemiBold

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        ClassCreateTopicSection(
            topic = state.topic,
            onTopicChange = onTopicChange,
            isAiMethod = isAiMethod
        )

        ClassTitledBlock(
            title = stringResource(Res.string.class_create_level_label),
            isRequired = true,
            titleStyle = titleStyle
        ) {
            ClassLevelTab(
                labels = ClassLevel.entries.map { stringResource(it.labelRes) },
                selectedIndex = state.selectedLevel.ordinal,
                onSelect = { index -> onLevelSelect(ClassLevel.entries[index]) }
            )
        }

        ClassTitledBlock(
            title = stringResource(Res.string.class_create_category_label),
            isRequired = true,
            titleStyle = titleStyle
        ) {
            ClassCategoryGrid(
                selectedCategories = state.selectedCategories,
                onCategorySelect = onCategorySelect
            )
        }
    }
}

@Composable
private fun ClassCreateTopicSection(
    topic: String,
    onTopicChange: (String) -> Unit,
    isAiMethod: Boolean,
    modifier: Modifier = Modifier
) {
    val helperColor = PickeTheme.colors.textMuted
    val helperStyle = PickeTheme.typography.captionLgMedium

    ClassTitledBlock(
        title = stringResource(Res.string.class_create_topic_label),
        modifier = modifier,
        isRequired = isAiMethod,
        contentSpacing = SpacingTokens.s8,
        titleStyle = PickeTheme.typography.bodySmSemiBold
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            PickeTextField(
                value = topic,
                onValueChange = onTopicChange,
                minHeight = ComponentNumberTokens.inputTextfieldHeight,
                textStyle = PickeTheme.typography.bodyXsMedium,
                placeholder = stringResource(Res.string.class_create_topic_placeholder),
                contentPadding = PaddingValues(
                    horizontal = SpacingTokens.s12,
                    vertical = SpacingTokens.s8
                )
            )

            if (isAiMethod) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.class_create_topic_helper),
                        modifier = Modifier.weight(1f),
                        color = helperColor,
                        style = helperStyle
                    )
                    Text(
                        text = stringResource(
                            Res.string.class_create_topic_count,
                            topic.length,
                            ClassCreateConditionUiState.TOPIC_MAX_LENGTH
                        ),
                        color = helperColor,
                        style = helperStyle
                    )
                }
            }
        }
    }
}

@Preview(name = "Pické 배틀", showBackground = true)
@Composable
private fun ClassCreateConditionStepPreview() {
    PickeTheme {
        ClassCreateConditionStep(
            state = ClassCreateConditionUiState(
                selectedCategories = listOf(ClassCategory.PHILOSOPHY, ClassCategory.SCIENCE)
            ),
            isAiMethod = false,
            onTopicChange = {},
            onLevelSelect = {},
            onCategorySelect = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}

@Preview(name = "커스텀 배틀", showBackground = true)
@Composable
private fun ClassCreateConditionStepAiPreview() {
    PickeTheme {
        ClassCreateConditionStep(
            state = ClassCreateConditionUiState(topic = "촉법소년"),
            isAiMethod = true,
            onTopicChange = {},
            onLevelSelect = {},
            onCategorySelect = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}