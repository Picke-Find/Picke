package com.picke.domain.feature.mypage.usecase

import com.picke.domain.feature.mypage.model.MyBattleRecordPage
import com.picke.domain.feature.mypage.repository.MyPageRepository

class GetMyBattleRecordsUseCase(
    private val myPageRepository: MyPageRepository
) {
    suspend operator fun invoke(cursor: String?, size: Int): Result<MyBattleRecordPage> {
        return myPageRepository.getMyBattleRecords(cursor, size)
    }
}