package com.picke.presentation.ui.classroom.classcreate.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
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
import com.picke.resources.class_create_topic_label
import com.picke.resources.class_create_topic_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ClassCreateConditionStep(
    state: ClassCreateConditionUiState,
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
        ClassTitledBlock(
            title = stringResource(Res.string.class_create_topic_label),
            contentSpacing = SpacingTokens.s8,
            titleStyle = titleStyle
        ) {
            PickeTextField(
                value = state.topic,
                onValueChange = onTopicChange,
                minHeight = ComponentNumberTokens.inputTextfieldHeight,
                textStyle = PickeTheme.typography.bodyXsMedium,
                placeholder = stringResource(Res.string.class_create_topic_placeholder),
                contentPadding = PaddingValues(
                    horizontal = SpacingTokens.s12,
                    vertical = SpacingTokens.s8
                )
            )
        }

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

@Preview(showBackground = true)
@Composable
private fun ClassCreateConditionStepPreview() {
    PickeTheme {
        ClassCreateConditionStep(
            state = ClassCreateConditionUiState(
                selectedCategories = listOf(ClassCategory.PHILOSOPHY, ClassCategory.SCIENCE)
            ),
            onTopicChange = {},
            onLevelSelect = {},
            onCategorySelect = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}