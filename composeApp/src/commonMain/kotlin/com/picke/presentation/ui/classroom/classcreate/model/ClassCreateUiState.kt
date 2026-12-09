package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

data class ClassCreateUiState(
    val step: ClassCreateStep = ClassCreateStep.METHOD,
    val method: ClassCreateMethod = ClassCreateMethod.CONTENT,
    val guideMethod: ClassCreateMethod? = null,
    val condition: ClassCreateConditionUiState = ClassCreateConditionUiState(),
    val selection: ClassCreateSelectionUiState = ClassCreateSelectionUiState(),
    val setting: ClassCreateSettingUiState,
    val dialog: ClassCreateDialog? = null,
    val isRequesting: Boolean = false
) {
    val isNextEnabled: Boolean
        get() = !isRequesting && when (step) {
            ClassCreateStep.METHOD, ClassCreateStep.SETTING -> true
            ClassCreateStep.CONDITION -> condition.selectedCategories.isNotEmpty()
            ClassCreateStep.SELECTION -> selection.selectedBattleId != null
        }

    val isSelectionLoading: Boolean
        get() = step == ClassCreateStep.SELECTION && isRequesting

    val isRecommendationEmpty: Boolean
        get() = isSelectionEmpty && !isRequesting

    internal val isSelectionEmpty: Boolean
        get() = step == ClassCreateStep.SELECTION && selection.battles.isEmpty()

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
    val selectedBattleId: Long? = null
) {
    val selectedBattle: ClassBattleUiModel?
        get() = battles.firstOrNull { it.battleId == selectedBattleId }
}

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