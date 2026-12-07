package com.picke.presentation.ui.alarm.model

sealed interface AlarmChange {

    data class UnreadStatusUpdated(val hasUnread: Boolean) : AlarmChange
}