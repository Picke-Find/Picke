package com.picke.domain.feature.auth.usecase

import com.picke.domain.feature.auth.repository.AuthRepository

class WithdrawUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(reason: String): Result<Unit> {
        return authRepository.withdraw(reason = reason)
    }
}