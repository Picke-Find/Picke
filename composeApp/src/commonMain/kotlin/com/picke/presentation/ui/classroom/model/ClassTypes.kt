package com.picke.presentation.ui.classroom.model

enum class ClassTicketDialog {
    NO_TICKET,
    EXPIRED
}

enum class ClassRole {
    OWNER,
    MEMBER;

    val isOwner: Boolean get() = this == OWNER

    companion object {
        fun from(value: String): ClassRole = entries.find { it.name == value } ?: MEMBER
    }
}