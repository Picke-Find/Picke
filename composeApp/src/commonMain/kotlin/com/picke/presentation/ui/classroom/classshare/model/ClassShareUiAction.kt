package com.picke.presentation.ui.classroom.classshare.model

sealed interface ClassShareUiAction {

    data object BackClick : ClassShareUiAction

    data class ShareCodeClick(val title: String, val text: String) : ClassShareUiAction

    data object CopyCodeClick : ClassShareUiAction

    data object GoToClassClick : ClassShareUiAction
}