package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel

data class ClassCreateUiState(
    val step: ClassCreateStep = ClassCreateStep.METHOD,
    val method: ClassCreateMethod = ClassCreateMethod.CONTENT,
    val guideMethod: ClassCreateMethod? = null,
    val topic: String = "",
    val selectedLevel: ClassLevel = ClassLevel.BEGINNER,
    val selectedCategories: List<ClassCategory> = listOf(ClassCategory.PHILOSOPHY),
    val battles: List<ClassBattleUiModel> = emptyList(),
    val selectedBattleId: Long? = null,
    val dialog: ClassCreateDialog? = null,
    val isRequesting: Boolean = false
) {
    val isNextEnabled: Boolean
        get() = !isRequesting && when (step) {
            ClassCreateStep.METHOD -> true
            ClassCreateStep.CONDITION -> selectedCategories.isNotEmpty()
            ClassCreateStep.SELECTION -> selectedBattleId != null
        }

    val isSelectionLoading: Boolean
        get() = step == ClassCreateStep.SELECTION && isRequesting

    val isRecommendationEmpty: Boolean
        get() = isSelectionEmpty && !isRequesting

    internal val isSelectionEmpty: Boolean
        get() = step == ClassCreateStep.SELECTION && battles.isEmpty()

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

    companion object {
        const val TOPIC_MAX_LENGTH = 50
    }
}