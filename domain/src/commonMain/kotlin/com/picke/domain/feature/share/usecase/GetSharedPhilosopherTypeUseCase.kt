package com.picke.domain.feature.share.usecase

import com.picke.domain.feature.mypage.model.PhilosopherTypeBoard
import com.picke.domain.feature.share.repository.ShareRepository

class GetSharedPhilosopherTypeUseCase(
    private val shareRepository: ShareRepository
) {
    suspend operator fun invoke(shareKey: String): Result<PhilosopherTypeBoard> {
        return shareRepository.getSharedPhilosopherType(shareKey)
    }
}