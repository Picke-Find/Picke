package com.picke.presentation.ui.classroom.classmember.model

sealed interface ClassMemberUiAction {

    sealed interface StateOnly : ClassMemberUiAction

    sealed interface SideEffectOnly : ClassMemberUiAction

    data object BackClick : SideEffectOnly

    data class QueryChange(val query: String) : StateOnly
}