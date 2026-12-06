package com.picke.domain.feature.mypage.repository

import com.picke.domain.feature.mypage.model.ContentHistoryPage
import com.picke.domain.feature.mypage.model.DiscussionHistoryPage
import com.picke.domain.feature.mypage.model.MyPageInfoBoard
import com.picke.domain.feature.mypage.model.NotificationSettingsBoard
import com.picke.domain.feature.mypage.model.PhilosopherTypeBoard
import com.picke.domain.feature.mypage.model.PointHistoryPage
import com.picke.domain.feature.mypage.model.ProfileUpdateBoard

interface MyPageRepository {
    suspend fun getDiscussionHistory(cursor: String?, size: Int): Result<DiscussionHistoryPage>
    suspend fun getContentHistory(cursor: String?, size: Int, activityType: String): Result<ContentHistoryPage>
    suspend fun getMyPageInfo(): Result<MyPageInfoBoard>
    suspend fun getNotificationSettings(): Result<NotificationSettingsBoard>
    suspend fun updateNotificationSettings(settings: NotificationSettingsBoard): Result<NotificationSettingsBoard>
    suspend fun updateProfile(nickname: String, characterType: String): Result<ProfileUpdateBoard>
    suspend fun getPhilosopherType(): Result<PhilosopherTypeBoard?>
    suspend fun getPointHistory(cursor: String?, size: Int): Result<PointHistoryPage>
}