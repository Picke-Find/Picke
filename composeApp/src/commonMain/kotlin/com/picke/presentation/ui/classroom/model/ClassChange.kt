package com.picke.presentation.ui.classroom.model

sealed interface ClassChange {

    data class Deleted(val classId: Long) : ClassChange

    data class Left(val classId: Long) : ClassChange

    data class MemberRemoved(val classId: Long) : ClassChange
}