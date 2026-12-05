package com.picke.presentation.ui.my.ticket.ticketregister.model

import com.picke.domain.feature.classroom.model.ClassTicketPreviewBoard

data class TicketPreviewUiModel(
    val maxMemberCount: Int,
    val usageLabel: String
)

fun ClassTicketPreviewBoard.toUiModel(): TicketPreviewUiModel =
    TicketPreviewUiModel(
        maxMemberCount = capacity,
        usageLabel = usageLabel
    )