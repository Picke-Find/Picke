package com.picke.presentation.ui.classroom.myclass.model

import com.picke.domain.feature.classroom.model.MyClassBoard
import com.picke.presentation.ui.classroom.model.ClassRole
import com.picke.presentation.util.parseServerLocalDateTime
import kotlinx.datetime.LocalDateTime

data class MyClassUiModel(
    val id: Long,
    val title: String,
    val topic: String,
    val isInProgress: Boolean,
    val activeMemberCount: Int,
    val deadline: LocalDateTime?,
    val isOwner: Boolean
)

fun MyClassBoard.toUiModel(): MyClassUiModel =
    MyClassUiModel(
        id = classId,
        title = name,
        topic = battleTitle,
        isInProgress = !closed,
        activeMemberCount = activeMemberCount,
        deadline = parseServerLocalDateTime(closeAt),
        isOwner = ClassRole.from(myRole).isOwner
    )