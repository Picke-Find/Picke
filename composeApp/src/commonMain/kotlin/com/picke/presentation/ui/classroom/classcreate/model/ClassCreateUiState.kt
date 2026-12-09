package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

private const val MIN_AI_TOPIC_LENGTH = 2

data class ClassCreateUiState(
    val step: ClassCreateStep = ClassCreateStep.METHOD,
    val method: ClassCreateMethod = ClassCreateMethod.CONTENT,
    val conditionMethod: ClassCreateMethod? = null,
    val guideMethod: ClassCreateMethod? = null,
    val condition: ClassCreateConditionUiState = ClassCreateConditionUiState(),
    val selection: ClassCreateSelectionUiState = ClassCreateSelectionUiState(),
    val setting: ClassCreateSettingUiState,
    val dialog: ClassCreateDialog? = null,
    val clarificationMessage: String? = null,
    val isRequesting: Boolean = false
) {
    val isAiMethod: Boolean
        get() = method == ClassCreateMethod.AI_TOPIC

    val isNextEnabled: Boolean
        get() = !isRequesting && when (step) {
            ClassCreateStep.METHOD, ClassCreateStep.SETTING -> true
            ClassCreateStep.CONDITION -> isConditionValid
            ClassCreateStep.SELECTION -> selection.selectedBattle != null
        }

    val isSelectionLoading: Boolean
        get() = step == ClassCreateStep.SELECTION && isRequesting

    val isRecommendationEmpty: Boolean
        get() = isSelectionEmpty && !isRequesting

    internal val isSelectionEmpty: Boolean
        get() = step == ClassCreateStep.SELECTION && selection.battles.isEmpty()

    internal val isMethodChanged: Boolean
        get() = step == ClassCreateStep.METHOD && conditionMethod != method

    internal val isConditionValid: Boolean
        get() = condition.selectedCategories.isNotEmpty() && !isTopicTooShort

    internal val isTopicTooShort: Boolean
        get() = isAiMethod && condition.topic.trim().length < MIN_AI_TOPIC_LENGTH

    internal val nextStep: ClassCreateStep?
        get() {
            val nextOrdinal = step.ordinal + 1
            return ClassCreateStep.entries.getOrNull(nextOrdinal)
        }

    internal val previousStep: ClassCreateStep?
        get() {
            val previousOrdinal = step.ordinal - 1
            return ClassCreateStep.entries.getOrNull(previousOrdinal)
        }
}

data class ClassCreateConditionUiState(
    val topic: String = "",
    val selectedLevel: ClassLevel = ClassLevel.BEGINNER,
    val selectedCategories: List<ClassCategory> = listOf(ClassCategory.PHILOSOPHY)
) {
    companion object {
        const val TOPIC_MAX_LENGTH = 50
    }
}

data class ClassCreateSelectionUiState(
    val battles: List<ClassBattleUiModel> = emptyList(),
    val selectedBattle: ClassBattleUiModel? = null,
    val topicDraftId: Long? = null,
    val topicBatchNo: Int = 0
)

data class ClassCreateSettingUiState(
    val className: String = "",
    val isClassNameInvalid: Boolean = false,
    val isDeadlineEnabled: Boolean = true,
    val deadline: LocalDateTime,
    val isDeadlineSheetVisible: Boolean = false,
    val isDeadlineOutOfRange: Boolean = false,
    val ticketEndDate: LocalDate? = null,
    val isCommentRequired: Boolean = false,
    val isOperatorParticipating: Boolean = false
)