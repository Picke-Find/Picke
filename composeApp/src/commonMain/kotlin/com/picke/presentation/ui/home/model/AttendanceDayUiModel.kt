package com.picke.presentation.ui.home.model

sealed interface AttendanceDayUiModel {

    data class Attended(val points: Int) : AttendanceDayUiModel

    data object Missed : AttendanceDayUiModel

    data object Upcoming : AttendanceDayUiModel

    data object Reward : AttendanceDayUiModel
}