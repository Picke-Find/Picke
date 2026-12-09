package com.picke.presentation.ui.classroom.model

import kotlinx.datetime.LocalDateTime

sealed interface ClassChange {

    val classId: Long

    data class Deleted(override val classId: Long) : ClassChange

    data class Left(override val classId: Long) : ClassChange

    data class MemberRemoved(override val classId: Long) : ClassChange

    data class Updated(
        override val classId: Long,
        val title: String,
        val deadline: LocalDateTime?
    ) : ClassChange
}