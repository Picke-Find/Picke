package com.picke.presentation.ui.battleentry.model

enum class BattleStep {
    NONE,
    PRE_VOTE,
    SCENARIO,
    COMPLETED;

    companion object {
        fun from(value: String): BattleStep = entries.find { it.name == value } ?: NONE
    }
}