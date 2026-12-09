package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

internal sealed interface ClassCreateMutation {

    sealed interface RequestFinished : ClassCreateMutation

    data class RequestFailed(val dialog: ClassCreateDialog) : RequestFinished

    data class TicketEndDateLoaded(val ticketEndDate: LocalDate?) : ClassCreateMutation

    data class BattlesLoaded(val battles: List<ClassBattleUiModel>) : RequestFinished

    data class SettingInvalid(
        val isClassNameInvalid: Boolean,
        val isDeadlineOutOfRange: Boolean
    ) : RequestFinished

    data class DeadlineReset(val deadline: LocalDateTime) : ClassCreateMutation
}