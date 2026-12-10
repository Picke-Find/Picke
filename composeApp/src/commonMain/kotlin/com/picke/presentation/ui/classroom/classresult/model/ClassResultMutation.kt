package com.picke.presentation.ui.classroom.classresult.model

import kotlinx.datetime.LocalDateTime

internal sealed interface ClassResultMutation {

    sealed interface RequestFinished : ClassResultMutation

    data object RequestFailed : RequestFinished

    data class ClassResultLoaded(
        val className: String,
        val isInProgress: Boolean,
        val tag: String?,
        val battleTitle: String,
        val deadline: LocalDateTime?,
        val summary: ClassResultSummaryUiModel,
        val tabContent: ClassResultTabContentUiModel
    ) : ClassResultMutation

    data object ClassResultLoadFailed : ClassResultMutation

    data class InsightRetried(val insight: ClassResultInsightUiModel) : RequestFinished

    data class ReportRetried(val report: ClassResultReportUiModel) : RequestFinished
}