package com.picke.presentation.model

sealed interface AppUiAction {

    data object MainEnter : AppUiAction
}