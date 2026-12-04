package com.picke.domain.feature.mypage.usecase

data class MyPageUseCases(
    val getPointHistoryUseCase: GetPointHistoryUseCase,
    val getDiscussionHistoryUseCase: GetDiscussionHistoryUseCase,
    val getContentHistoryUseCase: GetContentHistoryUseCase,
    val getMyPageInfoUseCase: GetMyPageInfoUseCase,
    val getMyRecapUseCase: GetMyRecapUseCase,
    val getNotificationSettingsUseCase: GetNotificationSettingsUseCase,
    val updateNotificationSettingsUseCase: UpdateNotificationSettingsUseCase
)