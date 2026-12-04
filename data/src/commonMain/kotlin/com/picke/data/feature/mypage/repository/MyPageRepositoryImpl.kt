package com.picke.data.feature.mypage.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.mypage.datasource.MyPageApi
import com.picke.data.feature.mypage.model.UpdateNotificationSettingsRequestDto
import com.picke.data.feature.mypage.model.toDomainModel
import com.picke.domain.feature.mypage.model.CreditHistoryPage
import com.picke.domain.feature.mypage.model.MyBattleRecordPage
import com.picke.domain.feature.mypage.model.MyContentActivityPage
import com.picke.domain.feature.mypage.model.MyPageInfoBoard
import com.picke.domain.feature.mypage.model.MyRecapBoard
import com.picke.domain.feature.mypage.model.NotificationSettingsBoard
import com.picke.domain.feature.mypage.model.ProfileUpdateBoard
import com.picke.domain.feature.mypage.repository.MyPageRepository

private const val PROFILE_EDIT_NOT_MIGRATED = "프로필 수정 화면을 옮길 때 구현"
private const val PHILOSOPHER_TYPE_NOT_MIGRATED = "나의 철학자 유형 화면을 옮길 때 구현"

internal class MyPageRepositoryImpl(
    private val myPageApi: MyPageApi
) : MyPageRepository {

    override suspend fun getMyBattleRecords(cursor: String?, size: Int): Result<MyBattleRecordPage> =
        apiCall {
            myPageApi.getMyBattleRecords(
                offset = cursor?.toInt(),
                size = size
            )
                .toResult("내 배틀 기록을 불러오지 못했습니다.")
                .map { it.toDomainModel() }
        }

    override suspend fun getMyContentActivities(
        cursor: String?,
        size: Int,
        activityType: String
    ): Result<MyContentActivityPage> = apiCall {
        myPageApi.getMyContentActivities(
            offset = cursor?.toInt(),
            size = size,
            activityType = activityType
        )
            .toResult("내 콘텐츠 활동을 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun getMyPageInfo(): Result<MyPageInfoBoard> = apiCall {
        myPageApi.getMyPageInfo()
            .toResult("마이페이지 정보를 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun getNotificationSettings(): Result<NotificationSettingsBoard> = apiCall {
        myPageApi.getNotificationSettings()
            .toResult("알림 설정을 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun updateNotificationSettings(settings: NotificationSettingsBoard): Result<NotificationSettingsBoard> =
        apiCall {
            val request = UpdateNotificationSettingsRequestDto(
                newBattleEnabled = settings.newBattleEnabled,
                battleResultEnabled = settings.battleResultEnabled,
                commentReplyEnabled = settings.commentReplyEnabled,
                newCommentEnabled = settings.newCommentEnabled,
                contentLikeEnabled = settings.contentLikeEnabled,
                marketingEventEnabled = settings.marketingEventEnabled
            )
            myPageApi.updateNotificationSettings(request)
                .toResult("알림 설정을 변경하지 못했습니다.")
                .map { it.toDomainModel() }
        }

    override suspend fun updateProfile(
        nickname: String,
        characterType: String
    ): Result<ProfileUpdateBoard> = TODO(PROFILE_EDIT_NOT_MIGRATED)

    override suspend fun getMyRecap(): Result<MyRecapBoard> = TODO(PHILOSOPHER_TYPE_NOT_MIGRATED)

    override suspend fun getCreditHistory(cursor: String?, size: Int): Result<CreditHistoryPage> =
        apiCall {
            myPageApi.getCreditHistory(
                offset = cursor?.toInt(),
                size = size
            )
                .toResult("포인트 내역을 불러오지 못했습니다.")
                .map { it.toDomainModel() }
        }
}