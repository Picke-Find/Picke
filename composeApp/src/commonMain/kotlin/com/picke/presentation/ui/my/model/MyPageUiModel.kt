package com.picke.presentation.ui.my.model

import com.picke.domain.feature.mypage.model.MyPageInfoBoard

data class MyPageUiModel(
    val profile: MyProfileUiModel,
    val philosopher: MyPhilosopherUiModel?,
    val currentPoint: Int
)

fun MyPageInfoBoard.toUiModel(): MyPageUiModel =
    MyPageUiModel(
        profile = profile.toUiModel(),
        philosopher = philosopher?.toUiModel(),
        currentPoint = tier.currentPoint
    )