package com.picke.presentation.ui.classroom.classresult.model

import com.picke.resources.Res
import com.picke.resources.class_result_report_tab
import com.picke.resources.class_result_summary_tab
import org.jetbrains.compose.resources.StringResource

enum class ClassResultTab(val labelRes: StringResource) {
    SUMMARY(Res.string.class_result_summary_tab),
    REPORT(Res.string.class_result_report_tab)
}

enum class ClassReportState {
    BEFORE_CLOSE,
    NOT_ELIGIBLE,
    PENDING,
    GENERATING,
    SUCCEEDED,
    LIMITED,
    FAILED;

    companion object {
        fun from(value: String): ClassReportState = entries.find { it.name == value } ?: PENDING
    }
}

enum class ClassFeedbackCoverage(val apiValue: String) {
    FULL("full"),
    PARTIAL("partial");

    companion object {
        fun from(value: String): ClassFeedbackCoverage =
            entries.find { it.apiValue == value } ?: FULL
    }
}