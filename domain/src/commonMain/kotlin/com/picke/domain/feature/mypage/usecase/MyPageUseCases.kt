package com.picke.domain.feature.mypage.usecase

data class MyPageUseCases(
    val getPointHistoryUseCase: GetPointHistoryUseCase,
    val getDiscussionHistoryUseCase: GetDiscussionHistoryUseCase,
    val getContentHistoryUseCase: GetContentHistoryUseCase,
    val getMyPageInfoUseCase: GetMyPageInfoUseCase,
    val getPhilosopherTypeUseCase: GetPhilosopherTypeUseCase,
    val getNotificationSettingsUseCase: GetNotificationSettingsUseCase,
    val updateNotificationSettingsUseCase: UpdateNotificationSettingsUseCase
)