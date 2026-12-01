package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveUiAction {

    sealed interface StateOnly : PerspectiveUiAction

    sealed interface SideEffectOnly : PerspectiveUiAction

    data object BackClick : SideEffectOnly

    data class OptionTabSelect(val optionId: Long?) : PerspectiveUiAction

    data class SortSelect(val sort: PerspectiveSort) : PerspectiveUiAction

    data object Refresh : PerspectiveUiAction

    data object ListEndReach : PerspectiveUiAction

    data class EditClick(
        val perspectiveId: Long,
        val content: String
    ) : PerspectiveUiAction

    data class DeleteClick(val perspectiveId: Long) : StateOnly

    data class SubmitClick(val content: String) : PerspectiveUiAction

    data object DeleteConfirm : PerspectiveUiAction

    data object DeleteDismiss : StateOnly
}