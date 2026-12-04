package com.picke.domain.feature.mypage.usecase

import com.picke.domain.feature.mypage.model.DiscussionHistoryPage
import com.picke.domain.feature.mypage.repository.MyPageRepository

class GetDiscussionHistoryUseCase(
    private val myPageRepository: MyPageRepository
) {
    suspend operator fun invoke(cursor: String?, size: Int): Result<DiscussionHistoryPage> {
        return myPageRepository.getDiscussionHistory(cursor, size)
    }
}