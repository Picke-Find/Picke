package com.picke.presentation.ui.classroom.classresult.model

import com.picke.domain.feature.classroom.model.ClassResultInsightBoard

data class ClassResultInsightUiModel(
    val state: ClassReportState,
    val insightText: String?,
    val bestComment: String?,
    val mostDebatedComment: String?
)

fun ClassResultInsightBoard.toUiModel(): ClassResultInsightUiModel = ClassResultInsightUiModel(
    state = ClassReportState.from(state),
    insightText = insightText,
    bestComment = bestComment,
    mostDebatedComment = mostDebatedComment
)