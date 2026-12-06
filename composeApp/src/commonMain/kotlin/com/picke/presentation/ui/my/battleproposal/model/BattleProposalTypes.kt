package com.picke.presentation.ui.my.battleproposal.model

const val BATTLE_PROPOSAL_MAX_CATEGORY_COUNT = 3
const val BATTLE_PROPOSAL_TOPIC_MAX_LENGTH = 100
const val BATTLE_PROPOSAL_DESCRIPTION_MAX_LENGTH = 200

enum class BattleProposalCategory(val apiValue: String) {
    PHILOSOPHY("철학"),
    LITERATURE("문학"),
    ART("예술"),
    SCIENCE("과학"),
    SOCIETY("사회"),
    HISTORY("역사")
}