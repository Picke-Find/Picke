package com.picke.presentation.ui.classroom.classresult.model

import kotlinx.datetime.LocalDateTime

data class ClassResultUiState(
    val isLoading: Boolean = true,
    val className: String = "",
    val isInProgress: Boolean = false,
    val tag: String? = null,
    val battleTitle: String = "",
    val deadline: LocalDateTime? = null,
    val hasSummaryTab: Boolean = false,
    val summary: ClassResultSummaryUiModel? = null,
    val insight: ClassResultInsightUiModel? = null,
    val isRequesting: Boolean = false
) {
    internal val isInsightRetryEnabled: Boolean
        get() = insight?.isRetryVisible == true && !isRequesting
}