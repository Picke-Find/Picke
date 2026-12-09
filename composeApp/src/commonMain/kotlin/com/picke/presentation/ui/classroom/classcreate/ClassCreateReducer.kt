package com.picke.presentation.ui.classroom.classcreate

import com.picke.presentation.ui.classroom.classcreate.model.ClassCategory
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMutation
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateStep
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiAction
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiState

private const val MAX_CATEGORY_COUNT = 3

internal fun reduce(state: ClassCreateUiState, action: ClassCreateUiAction): ClassCreateUiState =
    when (action) {
        is ClassCreateUiAction.SideEffectOnly -> state

        ClassCreateUiAction.BackClick -> state.copy(step = state.previousStep ?: state.step)

        ClassCreateUiAction.NextClick -> when {
            !state.isNextEnabled -> state

            state.nextStep == ClassCreateStep.SELECTION -> {
                state.copy(
                    step = ClassCreateStep.SELECTION,
                    battles = emptyList(),
                    selectedBattleId = null,
                    isRequesting = true
                )
            }

            else -> state.copy(step = state.nextStep ?: state.step)
        }

        is ClassCreateUiAction.MethodSelect -> state.copy(method = action.method)

        is ClassCreateUiAction.GuideClick -> state.copy(guideMethod = action.method)

        is ClassCreateUiAction.TopicChange -> {
            state.copy(topic = action.topic.take(ClassCreateUiState.TOPIC_MAX_LENGTH))
        }

        is ClassCreateUiAction.LevelSelect -> state.copy(selectedLevel = action.level)

        is ClassCreateUiAction.CategorySelect -> {
            state.copy(selectedCategories = state.selectedCategories.toggle(action.category))
        }

        ClassCreateUiAction.EditConditionClick -> state.copy(step = ClassCreateStep.CONDITION)

        is ClassCreateUiAction.BattleSelect -> state.copy(selectedBattleId = action.battleId)

        ClassCreateUiAction.GuideSheetDismiss -> state.copy(guideMethod = null)

        ClassCreateUiAction.DialogDismiss -> state.copy(dialog = null)
    }

internal fun reduce(state: ClassCreateUiState, mutation: ClassCreateMutation): ClassCreateUiState {
    val reduced = when (mutation) {
        is ClassCreateMutation.RequestFailed -> {
            state.copy(
                step = if (state.isSelectionEmpty) ClassCreateStep.CONDITION else state.step,
                dialog = mutation.dialog
            )
        }

        is ClassCreateMutation.BattlesLoaded -> state.copy(battles = mutation.battles)
    }

    return reduced.copy(isRequesting = false)
}

private fun List<ClassCategory>.toggle(category: ClassCategory): List<ClassCategory> =
    when {
        category in this -> this - category
        size < MAX_CATEGORY_COUNT -> this + category
        else -> this
    }