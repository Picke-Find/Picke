package com.picke.data.feature.classroom.model

import com.picke.data.common.error.requireField
import com.picke.domain.feature.classroom.model.ClassTicketBoard
import kotlinx.serialization.Serializable

@Serializable
data class ClassTicketResponseDto(
    val ticketId: Long,
    val capacity: Int,
    val status: String,
    val activatedAt: String?,
    val expiresAt: String?,
    val remainingDays: Int,
    val readGraceEndsAt: String?
)

fun ClassTicketResponseDto.toDomainModel(): ClassTicketBoard =
    ClassTicketBoard(
        ticketId = ticketId,
        capacity = capacity,
        status = status,
        activatedAt = activatedAt.requireField("ClassTicketResponseDto.activatedAt"),
        expiresAt = expiresAt.requireField("ClassTicketResponseDto.expiresAt"),
        remainingDays = remainingDays,
        readGraceEndsAt = readGraceEndsAt
    )