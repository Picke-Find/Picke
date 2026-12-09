package com.picke.presentation.ui.classroom.classcreate

import com.picke.presentation.ui.classroom.classcreate.model.ClassCategory
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateConditionUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateDialog
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMutation
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateSelectionUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateSettingUiState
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

            state.isMethodChanged -> {
                state.copy(
                    step = ClassCreateStep.CONDITION,
                    conditionMethod = state.method,
                    condition = ClassCreateConditionUiState()
                )
            }

            state.nextStep == ClassCreateStep.SELECTION -> {
                state.copy(
                    step = ClassCreateStep.SELECTION,
                    selection = ClassCreateSelectionUiState(),
                    isRequesting = true
                )
            }

            state.nextStep == null -> state.copy(isRequesting = true)

            else -> state.copy(step = state.nextStep ?: state.step)
        }

        is ClassCreateUiAction.MethodSelect -> state.copy(method = action.method)

        is ClassCreateUiAction.GuideClick -> state.copy(guideMethod = action.method)

        is ClassCreateUiAction.ConditionAction -> {
            state.copy(condition = reduceCondition(state.condition, action))
        }

        ClassCreateUiAction.EditConditionClick -> state.copy(step = ClassCreateStep.CONDITION)

        is ClassCreateUiAction.BattleSelect -> {
            state.copy(selection = state.selection.copy(selectedBattle = action.battle))
        }

        is ClassCreateUiAction.SettingAction -> {
            state.copy(setting = reduceSetting(state.setting, action))
        }

        ClassCreateUiAction.GuideSheetDismiss -> state.copy(guideMethod = null)

        ClassCreateUiAction.DialogDismiss -> state.copy(dialog = null, clarificationMessage = null)
    }

internal fun reduce(state: ClassCreateUiState, mutation: ClassCreateMutation): ClassCreateUiState {
    val reduced = when (mutation) {
        is ClassCreateMutation.RequestFailed -> {
            state.copy(
                step = if (state.isSelectionEmpty) ClassCreateStep.CONDITION else state.step,
                dialog = mutation.dialog
            )
        }

        is ClassCreateMutation.TicketEndDateLoaded -> {
            state.copy(setting = state.setting.copy(ticketEndDate = mutation.ticketEndDate))
        }

        is ClassCreateMutation.BattlesLoaded -> {
            state.copy(selection = state.selection.copy(battles = mutation.battles))
        }

        is ClassCreateMutation.SettingInvalid -> {
            val setting = state.setting.copy(
                isClassNameInvalid = mutation.isClassNameInvalid,
                isDeadlineOutOfRange = mutation.isDeadlineOutOfRange
            )
            state.copy(setting = setting)
        }

        is ClassCreateMutation.TopicDraftCreated -> {
            val selection = state.selection.copy(topicDraftId = mutation.draftId, topicBatchNo = 0)
            state.copy(selection = selection)
        }

        is ClassCreateMutation.TopicsSuggested -> {
            val selection =
                state.selection.copy(battles = mutation.battles, topicBatchNo = mutation.batchNo)
            state.copy(selection = selection)
        }

        is ClassCreateMutation.TopicClarificationNeeded -> {
            state.copy(
                step = ClassCreateStep.CONDITION,
                dialog = ClassCreateDialog.TOPIC_CLARIFICATION_NEEDED,
                clarificationMessage = mutation.message?.ifBlank { null }
            )
        }

        ClassCreateMutation.TopicSuggestLimitReached -> state.copy(step = if (state.isSelectionEmpty) ClassCreateStep.CONDITION else state.step)

        is ClassCreateMutation.DeadlineReset -> {
            val setting = state.setting.copy(
                deadline = mutation.deadline,
                isDeadlineOutOfRange = false
            )
            state.copy(setting = setting)
        }
    }

    return if (mutation is ClassCreateMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}

private fun reduceCondition(
    state: ClassCreateConditionUiState,
    action: ClassCreateUiAction.ConditionAction
): ClassCreateConditionUiState =
    when (action) {
        is ClassCreateUiAction.TopicChange -> {
            state.copy(topic = action.topic.take(ClassCreateConditionUiState.TOPIC_MAX_LENGTH))
        }

        is ClassCreateUiAction.LevelSelect -> state.copy(selectedLevel = action.level)

        is ClassCreateUiAction.CategorySelect -> {
            state.copy(selectedCategories = state.selectedCategories.toggle(action.category))
        }
    }

private fun reduceSetting(
    state: ClassCreateSettingUiState,
    action: ClassCreateUiAction.SettingAction
): ClassCreateSettingUiState =
    when (action) {
        is ClassCreateUiAction.ClassNameChange -> {
            state.copy(className = action.name, isClassNameInvalid = false)
        }

        is ClassCreateUiAction.DeadlineToggle -> {
            state.copy(isDeadlineEnabled = action.isEnabled, isDeadlineOutOfRange = false)
        }

        ClassCreateUiAction.DeadlineFieldClick -> {
            state.copy(isDeadlineSheetVisible = state.isDeadlineEnabled)
        }

        is ClassCreateUiAction.CommentRequiredToggle -> {
            state.copy(isCommentRequired = action.isRequired)
        }

        is ClassCreateUiAction.OperatorParticipationToggle -> {
            state.copy(isOperatorParticipating = action.isParticipating)
        }

        is ClassCreateUiAction.DeadlineConfirm -> {
            state.copy(
                deadline = action.deadline,
                isDeadlineSheetVisible = false,
                isDeadlineOutOfRange = false
            )
        }

        ClassCreateUiAction.DeadlineSheetDismiss -> state.copy(isDeadlineSheetVisible = false)
    }

private fun List<ClassCategory>.toggle(category: ClassCategory): List<ClassCategory> =
    when {
        category in this -> this - category
        size < MAX_CATEGORY_COUNT -> this + category
        else -> this
    }