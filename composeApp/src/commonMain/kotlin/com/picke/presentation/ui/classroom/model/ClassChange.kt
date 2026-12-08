package com.picke.presentation.ui.classroom.model

sealed interface ClassChange {

    data class Deleted(val classId: Long) : ClassChange
}