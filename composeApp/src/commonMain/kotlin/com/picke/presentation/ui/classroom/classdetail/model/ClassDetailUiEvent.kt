package com.picke.presentation.ui.classroom.classdetail.model

sealed interface ClassDetailUiEvent {

    data object NavigateBack : ClassDetailUiEvent

    data class NavigateToClassMember(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassEdit(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassShare(val classId: Long) : ClassDetailUiEvent

    data object ShowLoadFailedToast : ClassDetailUiEvent

    data object ShowActionFailedToast : ClassDetailUiEvent

    data object ShowClassClosedToast : ClassDetailUiEvent
}