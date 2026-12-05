package com.picke.presentation.ui.my.ticket.model

enum class ClassTicketStatus {
    ACTIVE,
    EXPIRED;

    companion object {
        fun from(value: String): ClassTicketStatus = entries.find { it.name == value } ?: EXPIRED
    }
}