package com.picke.presentation.ui.my.philosophertype.model

sealed interface PhilosopherTypeUiAction {

    data object BackClick : PhilosopherTypeUiAction
}