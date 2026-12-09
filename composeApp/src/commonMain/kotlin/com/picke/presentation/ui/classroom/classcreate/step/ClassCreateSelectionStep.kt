package com.picke.presentation.ui.classroom.classcreate.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classcreate.component.ClassBattleCardSkeleton
import com.picke.presentation.ui.classroom.classcreate.component.ClassSelectedConditionRow
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateSelectionUiState
import com.picke.presentation.ui.classroom.component.ClassBattleCard
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_create_recommend_empty
import com.picke.resources.class_create_result_count
import com.picke.resources.class_create_result_count_loading
import com.picke.resources.class_create_topic_generating
import org.jetbrains.compose.resources.stringResource

private const val SKELETON_COUNT = 3

@Composable
internal fun ClassCreateSelectionStep(
    state: ClassCreateSelectionUiState,
    conditions: List<String>,
    isLoading: Boolean,
    isEmpty: Boolean,
    isAiMethod: Boolean,
    onEditConditionClick: () -> Unit,
    onBattleSelect: (ClassBattleUiModel) -> Unit,
    onBattlePreviewClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        ClassSelectedConditionRow(
            conditions = conditions,
            onEditClick = onEditConditionClick
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        ClassCreateResultSection(
            battles = state.battles,
            selectedBattle = state.selectedBattle,
            onBattleSelect = onBattleSelect,
            onBattlePreviewClick = onBattlePreviewClick,
            isLoading = isLoading,
            isEmpty = isEmpty,
            isAiMethod = isAiMethod
        )
    }
}

@Composable
private fun ClassCreateResultSection(
    battles: List<ClassBattleUiModel>,
    selectedBattle: ClassBattleUiModel?,
    onBattleSelect: (ClassBattleUiModel) -> Unit,
    onBattlePreviewClick: (Long) -> Unit,
    isLoading: Boolean,
    isEmpty: Boolean,
    isAiMethod: Boolean,
    modifier: Modifier = Modifier
) {
    val resultText = when {
        isLoading && isAiMethod -> stringResource(Res.string.class_create_topic_generating)
        isLoading -> stringResource(Res.string.class_create_result_count_loading)
        else -> stringResource(Res.string.class_create_result_count, battles.size)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
    ) {
        Text(
            text = resultText,
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodySmSemiBold
        )

        if (isEmpty) {
            PickeEmptyState(
                message = stringResource(Res.string.class_create_recommend_empty),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = SpacingTokens.s80)
            )
        }

        if (isLoading) {
            repeat(SKELETON_COUNT) {
                ClassBattleCardSkeleton()
            }
        }

        battles.forEach { battle ->
            val onPreviewClick: (() -> Unit)? =
                if (isAiMethod) null else ({ onBattlePreviewClick(battle.battleId) })

            ClassBattleCard(
                battle = battle,
                isSelected = battle == selectedBattle,
                onClick = { onBattleSelect(battle) },
                onPreviewClick = onPreviewClick
            )
        }
    }
}

@Preview(name = "추천 목록", showBackground = true)
@Composable
private fun ClassCreateSelectionStepPreview() {
    val battle = DummyData.dummyClassBattles.first()

    PickeTheme {
        ClassCreateSelectionStep(
            state = ClassCreateSelectionUiState(
                battles = listOf(battle, battle.copy(battleId = 102L)),
                selectedBattle = battle
            ),
            conditions = listOf("촉법소년", "초급", "사회"),
            isLoading = false,
            isEmpty = false,
            isAiMethod = false,
            onEditConditionClick = {},
            onBattleSelect = {},
            onBattlePreviewClick = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun ClassCreateSelectionStepLoadingPreview() {
    PickeTheme {
        ClassCreateSelectionStep(
            state = ClassCreateSelectionUiState(),
            conditions = listOf("초급", "사회"),
            isLoading = true,
            isEmpty = false,
            isAiMethod = false,
            onEditConditionClick = {},
            onBattleSelect = {},
            onBattlePreviewClick = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}

@Preview(name = "추천 없음", showBackground = true)
@Composable
private fun ClassCreateSelectionStepEmptyPreview() {
    PickeTheme {
        ClassCreateSelectionStep(
            state = ClassCreateSelectionUiState(),
            conditions = listOf("초급", "사회"),
            isLoading = false,
            isEmpty = true,
            isAiMethod = false,
            onEditConditionClick = {},
            onBattleSelect = {},
            onBattlePreviewClick = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}

@Preview(name = "AI 질문 생성 중", showBackground = true)
@Composable
private fun ClassCreateSelectionStepGeneratingPreview() {
    PickeTheme {
        ClassCreateSelectionStep(
            state = ClassCreateSelectionUiState(),
            conditions = listOf("촉법소년", "초급", "사회"),
            isLoading = true,
            isEmpty = false,
            isAiMethod = true,
            onEditConditionClick = {},
            onBattleSelect = {},
            onBattlePreviewClick = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}