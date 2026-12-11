package com.picke.presentation.ui.classroom.classresult.model

internal data class ClassResultTabContentUiModel(
    val hasSummaryTab: Boolean,
    val hasReportTab: Boolean,
    val insight: ClassResultInsightUiModel?,
    val report: ClassResultReportUiModel?,
    val receivedLikeCount: Int?
)