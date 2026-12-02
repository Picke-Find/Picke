package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveChange {

    data class Updated(val perspective: PerspectiveUiModel) : PerspectiveChange
}