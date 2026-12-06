package com.picke.domain.feature.mypage.usecase

import com.picke.domain.feature.mypage.model.PhilosopherTypeBoard
import com.picke.domain.feature.mypage.repository.MyPageRepository

class GetPhilosopherTypeUseCase(
    private val myPageRepository: MyPageRepository
) {
    suspend operator fun invoke(): Result<PhilosopherTypeBoard?> {
        return myPageRepository.getPhilosopherType()
    }
}