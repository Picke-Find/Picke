package com.picke.presentation.ui.classroom.classresult.model

sealed interface ClassResultUiEvent {

    data object NavigateBack : ClassResultUiEvent

    data class NavigateToClassMyOpinion(val classId: Long) : ClassResultUiEvent

    data object ShowLoadFailedToast : ClassResultUiEvent

    data object ShowResultExpiredToast : ClassResultUiEvent

    data object ShowActionFailedToast : ClassResultUiEvent
}