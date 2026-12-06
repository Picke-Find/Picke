package com.picke.presentation.ui.my.battleproposal

import com.picke.presentation.ui.my.battleproposal.model.BATTLE_PROPOSAL_MAX_CATEGORY_COUNT
import com.picke.presentation.ui.my.battleproposal.model.BATTLE_PROPOSAL_TOPIC_MAX_LENGTH
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalCategory
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalMutation
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiAction
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiState

internal fun reduce(
    state: BattleProposalUiState,
    action: BattleProposalUiAction
): BattleProposalUiState = when (action) {
    is BattleProposalUiAction.SideEffectOnly -> state

    is BattleProposalUiAction.CategoryClick -> state.toggleCategory(action.category)

    is BattleProposalUiAction.TopicChange -> {
        state.copy(topic = action.topic.take(BATTLE_PROPOSAL_TOPIC_MAX_LENGTH))
    }

    is BattleProposalUiAction.SubmitClick -> if (state.isSubmitEnabled) state.copy(isRequesting = true) else state

    BattleProposalUiAction.PointShortageConfirm -> state.copy(isPointShortageDialogVisible = false)

    BattleProposalUiAction.PointShortageDismiss -> state.copy(isPointShortageDialogVisible = false)
}

internal fun reduce(
    state: BattleProposalUiState,
    mutation: BattleProposalMutation
): BattleProposalUiState {
    val reduced = when (mutation) {
        BattleProposalMutation.RequestFailed -> state

        BattleProposalMutation.Submitted -> state

        BattleProposalMutation.PointShortage -> state.copy(isPointShortageDialogVisible = true)
    }
    return reduced.copy(isRequesting = false)
}

private fun BattleProposalUiState.toggleCategory(category: BattleProposalCategory): BattleProposalUiState {
    val updatedCategories = when {
        category in selectedCategories -> selectedCategories - category
        selectedCategories.size < BATTLE_PROPOSAL_MAX_CATEGORY_COUNT -> selectedCategories + category
        else -> selectedCategories
    }
    return copy(selectedCategories = updatedCategories)
}