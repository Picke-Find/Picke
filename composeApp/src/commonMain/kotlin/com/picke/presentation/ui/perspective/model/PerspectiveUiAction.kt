package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveUiAction {

    sealed interface StateOnly : PerspectiveUiAction

    sealed interface SideEffectOnly : PerspectiveUiAction

    data object BackClick : SideEffectOnly

    data object ClassReportClick : SideEffectOnly

    data class OptionTabSelect(val optionId: Long?) : StateOnly

    data class SortSelect(val sort: PerspectiveSort) : StateOnly

    data object Refresh : PerspectiveUiAction

    data class PerspectiveClick(val perspectiveId: Long) : SideEffectOnly

    data class LikeClick(
        val perspectiveId: Long,
        val isLiked: Boolean,
        val isMine: Boolean
    ) : PerspectiveUiAction

    data class EditClick(
        val perspectiveId: Long,
        val content: String
    ) : PerspectiveUiAction

    data class DeleteClick(val perspectiveId: Long) : StateOnly

    data class ReportClick(val perspectiveId: Long) : StateOnly

    data class SubmitClick(val content: String) : PerspectiveUiAction

    data object DeleteConfirm : PerspectiveUiAction

    data object ReportConfirm : PerspectiveUiAction

    data class SubmitRetryConfirm(val content: String) : PerspectiveUiAction

    data object DialogDismiss : StateOnly
}