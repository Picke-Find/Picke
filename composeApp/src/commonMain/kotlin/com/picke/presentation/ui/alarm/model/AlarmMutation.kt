package com.picke.presentation.ui.alarm.model

internal sealed interface AlarmMutation {

    sealed interface RequestFinished : AlarmMutation

    data class AlarmStatusLoaded(val hasUnread: Boolean) : AlarmMutation

    data object AllAlarmsRead : RequestFinished

    data class AllAlarmsReadFailed(val previousHasUnread: Boolean?) : RequestFinished
}