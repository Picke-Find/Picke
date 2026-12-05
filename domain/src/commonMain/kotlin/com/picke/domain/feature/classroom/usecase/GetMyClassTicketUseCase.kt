package com.picke.domain.feature.classroom.usecase

import com.picke.domain.common.exception.ApiErrorCode
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.model.ClassTicketBoard
import com.picke.domain.feature.classroom.repository.ClassroomRepository

class GetMyClassTicketUseCase(
    private val classroomRepository: ClassroomRepository
) {
    suspend operator fun invoke(): Result<ClassTicketBoard?> {
        return classroomRepository.getMyClassTicket()
            .recoverCatching { error ->
                if ((error as? ApiErrorException)?.code == ApiErrorCode.TICKET_404) {
                    null
                } else {
                    throw error
                }
            }
    }
}