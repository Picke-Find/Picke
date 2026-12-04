package com.picke.domain.feature.mypage.usecase

import com.picke.domain.feature.mypage.model.PointHistoryPage
import com.picke.domain.feature.mypage.repository.MyPageRepository

class GetPointHistoryUseCase(
    private val myPageRepository: MyPageRepository
) {
    suspend operator fun invoke(cursor: String?, size: Int): Result<PointHistoryPage> {
        return myPageRepository.getPointHistory(cursor, size)
    }
}