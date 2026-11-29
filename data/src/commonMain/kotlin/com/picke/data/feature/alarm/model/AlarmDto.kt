package com.picke.data.feature.alarm.model

import kotlinx.serialization.Serializable

@Serializable
data class AlarmUnreadDto(
    val hasUnread: Boolean
)