package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveUiAction {

    sealed interface SideEffectOnly : PerspectiveUiAction

    data object BackClick : SideEffectOnly

    data class OptionTabSelect(val optionId: Long?) : PerspectiveUiAction

    data class SortSelect(val sort: PerspectiveSort) : PerspectiveUiAction

    data object Refresh : PerspectiveUiAction

    data object ListEndReach : PerspectiveUiAction
}