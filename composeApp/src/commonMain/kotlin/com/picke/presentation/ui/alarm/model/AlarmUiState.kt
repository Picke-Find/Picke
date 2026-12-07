package com.picke.presentation.ui.alarm.model

data class AlarmUiState(
    val isRequesting: Boolean = false,
    val selectedCategory: AlarmCategory = AlarmCategory.ALL,
    val hasUnread: Boolean? = null
) {
    val isReadAllEnabled: Boolean
        get() = hasUnread != false && !isRequesting
}