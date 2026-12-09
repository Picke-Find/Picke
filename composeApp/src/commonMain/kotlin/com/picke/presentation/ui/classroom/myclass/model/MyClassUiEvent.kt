package com.picke.presentation.ui.classroom.myclass.model

sealed interface MyClassUiEvent {

    data object NavigateBack : MyClassUiEvent

    data class NavigateToClassDetail(val classId: Long) : MyClassUiEvent

    data class NavigateToClassEdit(val classId: Long) : MyClassUiEvent

    data class NavigateToClassShare(val classId: Long) : MyClassUiEvent

    data object ShowLoadFailedToast : MyClassUiEvent

    data object ShowActionFailedToast : MyClassUiEvent

    data object ShowClassClosedToast : MyClassUiEvent
}