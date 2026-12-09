package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import kotlinx.datetime.LocalDateTime

sealed interface ClassCreateUiAction {

    sealed interface StateOnly : ClassCreateUiAction

    sealed interface SideEffectOnly : ClassCreateUiAction

    sealed interface ConditionAction : ClassCreateUiAction

    sealed interface SettingAction : ClassCreateUiAction

    data object BackClick : ClassCreateUiAction

    data object NextClick : ClassCreateUiAction

    data class MethodSelect(val method: ClassCreateMethod) : StateOnly

    data class GuideClick(val method: ClassCreateMethod) : StateOnly

    data class TopicChange(val topic: String) : StateOnly, ConditionAction

    data class LevelSelect(val level: ClassLevel) : StateOnly, ConditionAction

    data class CategorySelect(val category: ClassCategory) : StateOnly, ConditionAction

    data object EditConditionClick : StateOnly

    data class BattleSelect(val battle: ClassBattleUiModel) : StateOnly

    data class BattlePreviewClick(val battleId: Long) : SideEffectOnly

    data class ClassNameChange(val name: String) : StateOnly, SettingAction

    data class DeadlineToggle(val isEnabled: Boolean) : SettingAction

    data object DeadlineFieldClick : StateOnly, SettingAction

    data class CommentRequiredToggle(val isRequired: Boolean) : StateOnly, SettingAction

    data class OperatorParticipationToggle(val isParticipating: Boolean) : StateOnly, SettingAction

    data object GuideSheetDismiss : StateOnly

    data class DeadlineConfirm(val deadline: LocalDateTime) : StateOnly, SettingAction

    data object DeadlineSheetDismiss : StateOnly, SettingAction

    data object DialogDismiss : StateOnly
}