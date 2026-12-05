package com.picke.presentation.ui.my.ticket.model

import com.picke.domain.feature.classroom.model.ClassTicketBoard
import com.picke.presentation.util.formatDate

data class TicketUiModel(
    val status: ClassTicketStatus,
    val maxMemberCount: Int,
    val startDateText: String,
    val endDateText: String
)

fun ClassTicketBoard.toUiModel(): TicketUiModel =
    TicketUiModel(
        status = ClassTicketStatus.from(status),
        maxMemberCount = capacity,
        startDateText = formatDate(activatedAt),
        endDateText = formatDate(expiresAt)
    )