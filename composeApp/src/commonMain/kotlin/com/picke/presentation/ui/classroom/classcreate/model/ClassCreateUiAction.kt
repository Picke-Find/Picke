package com.picke.presentation.ui.classroom.classcreate.model

sealed interface ClassCreateUiAction {

    sealed interface StateOnly : ClassCreateUiAction

    sealed interface SideEffectOnly : ClassCreateUiAction

    data object BackClick : ClassCreateUiAction

    data object NextClick : ClassCreateUiAction

    data class MethodSelect(val method: ClassCreateMethod) : StateOnly

    data class GuideClick(val method: ClassCreateMethod) : StateOnly

    data class TopicChange(val topic: String) : StateOnly

    data class LevelSelect(val level: ClassLevel) : StateOnly

    data class CategorySelect(val category: ClassCategory) : StateOnly

    data object EditConditionClick : StateOnly

    data class BattleSelect(val battleId: Long) : StateOnly

    data class BattlePreviewClick(val battleId: Long) : SideEffectOnly

    data object GuideSheetDismiss : StateOnly

    data object DialogDismiss : StateOnly
}