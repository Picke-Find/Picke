package com.picke.presentation.ui.classroom.classcreate.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classcreate.model.ClassCategory
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import org.jetbrains.compose.resources.stringResource

private const val CATEGORY_COLUMNS = 3

@Composable
fun ClassCategoryGrid(
    selectedCategories: List<ClassCategory>,
    onCategorySelect: (ClassCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        ClassCategory.entries.chunked(CATEGORY_COLUMNS).forEach { rowCategories ->
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                rowCategories.forEach { category ->
                    ClassOptionChip(
                        text = stringResource(category.labelRes),
                        isSelected = category in selectedCategories,
                        onClick = { onCategorySelect(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassCategoryGridPreview() {
    PickeTheme {
        ClassCategoryGrid(
            selectedCategories = listOf(ClassCategory.PHILOSOPHY, ClassCategory.SCIENCE),
            onCategorySelect = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}