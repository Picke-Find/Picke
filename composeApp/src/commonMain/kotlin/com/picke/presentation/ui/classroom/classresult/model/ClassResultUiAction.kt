package com.picke.presentation.ui.classroom.classresult.model

sealed interface ClassResultUiAction {

    data object BackClick : ClassResultUiAction
}