package com.picke.domain.feature.mypage.usecase

import com.picke.domain.feature.mypage.model.ContentHistoryPage
import com.picke.domain.feature.mypage.repository.MyPageRepository

class GetContentHistoryUseCase(
    private val myPageRepository: MyPageRepository
) {
    suspend operator fun invoke(cursor: String?, size: Int, activityType: String): Result<ContentHistoryPage> {
        return myPageRepository.getContentHistory(cursor, size, activityType)
    }
}