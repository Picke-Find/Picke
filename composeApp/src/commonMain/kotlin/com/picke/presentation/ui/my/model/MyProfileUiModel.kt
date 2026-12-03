package com.picke.presentation.ui.my.model

import com.picke.domain.feature.mypage.model.MyProfile

data class MyProfileUiModel(
    val userTag: String,
    val nickname: String,
    val characterImageUrl: String
)

fun MyProfile.toUiModel(): MyProfileUiModel =
    MyProfileUiModel(
        userTag = userTag,
        nickname = nickname,
        characterImageUrl = characterImageUrl
    )