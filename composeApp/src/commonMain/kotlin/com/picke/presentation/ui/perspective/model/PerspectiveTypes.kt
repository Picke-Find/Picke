package com.picke.presentation.ui.perspective.model

enum class PerspectiveStatus {
    PUBLISHED,
    PENDING,
    REJECTED;

    companion object {
        fun from(value: String): PerspectiveStatus = entries.find { it.name == value } ?: PUBLISHED
    }
}

enum class PerspectiveSort(val apiValue: String) {
    POPULAR("popular"),
    LATEST("latest")
}

sealed interface PerspectiveDialog {
    val perspectiveId: Long

    data class Delete(override val perspectiveId: Long) : PerspectiveDialog

    data class Report(override val perspectiveId: Long) : PerspectiveDialog
}