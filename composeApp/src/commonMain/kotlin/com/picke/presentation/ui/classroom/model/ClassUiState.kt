package com.picke.presentation.ui.classroom.model

data class ClassUiState(
    val ticketDialog: ClassTicketDialog? = null,
    val isRequesting: Boolean = false
)