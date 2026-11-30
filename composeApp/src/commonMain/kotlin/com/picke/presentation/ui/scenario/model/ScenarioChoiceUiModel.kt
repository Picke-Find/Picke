package com.picke.presentation.ui.scenario.model

data class ScenarioChoiceUiModel(
    val scriptIndex: Int,
    val options: List<ScenarioOptionUiModel>,
    val selectedOptionId: Long
)