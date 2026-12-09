package com.picke.presentation.ui.classroom.classshare.model

import com.picke.domain.feature.classroom.model.ClassDetailBoard
import com.picke.presentation.util.parseServerLocalDateTime
import kotlinx.datetime.LocalDateTime

data class ClassShareInfoUiModel(
    val className: String,
    val deadline: LocalDateTime?,
    val code: String
)

fun ClassDetailBoard.toUiModel(): ClassShareInfoUiModel =
    ClassShareInfoUiModel(
        className = name,
        deadline = parseServerLocalDateTime(closeAt),
        code = inviteCode
    )