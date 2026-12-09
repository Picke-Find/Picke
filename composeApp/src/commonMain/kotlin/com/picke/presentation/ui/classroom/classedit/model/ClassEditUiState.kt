package com.picke.presentation.ui.classroom.classedit.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

data class ClassEditUiState(
    val isLoading: Boolean = true,
    val originalClassName: String? = null,
    val className: String = "",
    val isClassNameInvalid: Boolean = false,
    val originalDeadline: LocalDateTime? = null,
    val deadline: LocalDateTime? = null,
    val isDeadlineSheetVisible: Boolean = false,
    val isDeadlineOutOfRange: Boolean = false,
    val ticketEndDate: LocalDate? = null,
    val battle: ClassBattleUiModel? = null,
    val isRequesting: Boolean = false
) {
    val isSaveEnabled: Boolean
        get() = !isRequesting && deadline != null && isChanged

    val isDeadlineChanged: Boolean
        get() = deadline != originalDeadline

    private val isChanged: Boolean
        get() = className.trim() != originalClassName || isDeadlineChanged
}