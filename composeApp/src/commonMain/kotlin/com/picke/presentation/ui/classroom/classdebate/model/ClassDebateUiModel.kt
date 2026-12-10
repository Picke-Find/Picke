package com.picke.presentation.ui.classroom.classdebate.model

import com.picke.domain.feature.classroom.model.ClassDebateBoard

data class ClassDebateUiModel(
    val round: Int,
    val status: ClassDebateStatus,
    val canReply: Boolean,
    val canRetry: Boolean,
    val myChoice: String,
    val opponentName: String,
    val opponentImageUrl: String?,
    val messages: List<ClassDebateMessageUiModel>,
    val replyMinLength: Int,
    val replyMaxLength: Int
)

fun ClassDebateBoard.toUiModel(): ClassDebateUiModel = ClassDebateUiModel(
    round = round,
    status = ClassDebateStatus.from(status),
    canReply = canReply,
    canRetry = canRetry,
    myChoice = participantOption.title,
    opponentName = philosopher.name,
    opponentImageUrl = philosopher.imageUrl,
    messages = messages.map { it.toUiModel() },
    replyMinLength = replyMinLength,
    replyMaxLength = replyMaxLength
)