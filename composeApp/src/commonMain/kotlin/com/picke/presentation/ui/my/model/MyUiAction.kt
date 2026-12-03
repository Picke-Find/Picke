package com.picke.presentation.ui.my.model

sealed interface MyUiAction {

    data object Refresh : MyUiAction
}