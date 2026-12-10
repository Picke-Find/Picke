package com.picke.presentation.ui.classroom.classresult.model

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