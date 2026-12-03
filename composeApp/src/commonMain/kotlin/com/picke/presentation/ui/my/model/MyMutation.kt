package com.picke.presentation.ui.my.model

internal sealed interface MyMutation {

    data class MyPageLoaded(val myPage: MyPageUiModel) : MyMutation

    data object MyPageLoadFailed : MyMutation

    data class AlarmStatusLoaded(val hasNewNotice: Boolean) : MyMutation
}