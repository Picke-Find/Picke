package com.picke.presentation.ui.classroom.classdetail.model

import com.picke.domain.feature.classroom.model.ClassDetailBoard
import com.picke.presentation.ui.classroom.model.ClassRole
import com.picke.presentation.util.parseServerLocalDateTime
import kotlinx.datetime.LocalDateTime

data class ClassDetailInfoUiModel(
    val isOwner: Boolean,
    val isInProgress: Boolean,
    val title: String,
    val activeMemberCount: Int,
    val deadline: LocalDateTime?
)

fun ClassDetailBoard.toUiModel(): ClassDetailInfoUiModel =
    ClassDetailInfoUiModel(
        isOwner = ClassRole.from(myRole).isOwner,
        isInProgress = !closed,
        title = name,
        activeMemberCount = activeMemberCount,
        deadline = parseServerLocalDateTime(closeAt)
    )