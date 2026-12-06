package com.picke.presentation.ui.my.noticeevent.model

enum class NoticeEventTab(val apiValue: String) {
    NOTICE("NOTICE"),
    EVENT("EVENT");

    companion object {
        fun from(value: String): NoticeEventTab = entries.find { it.apiValue == value } ?: NOTICE
    }
}