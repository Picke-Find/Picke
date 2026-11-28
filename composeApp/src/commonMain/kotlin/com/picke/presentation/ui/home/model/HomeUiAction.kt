package com.picke.presentation.ui.home.model

sealed interface HomeUiAction {

    data object Refresh : HomeUiAction
}