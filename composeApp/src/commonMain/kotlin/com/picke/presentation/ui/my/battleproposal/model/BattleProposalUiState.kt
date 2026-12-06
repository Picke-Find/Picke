package com.picke.presentation.ui.my.battleproposal.model

data class BattleProposalUiState(
    val selectedCategories: List<BattleProposalCategory> = emptyList(),
    val topic: String = "",
    val isPointShortageDialogVisible: Boolean = false,
    val isRequesting: Boolean = false
) {
    val isSubmitEnabled: Boolean
        get() = !isRequesting && selectedCategories.isNotEmpty() && topic.isNotBlank()
}