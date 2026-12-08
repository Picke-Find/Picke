package com.picke.presentation.ui.home.model

enum class WeeklyAttendanceStatus {
    ATTENDED,
    NOT_ATTENDED,
    PENDING;

    companion object {
        fun from(value: String): WeeklyAttendanceStatus =
            entries.find { it.name == value } ?: NOT_ATTENDED
    }
}