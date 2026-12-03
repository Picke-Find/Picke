package com.picke.presentation.ui.my.model

data class MyUiState(
    val isLoading: Boolean = true,
    val hasNewNotice: Boolean = false,
    val myPage: MyPageUiModel? = null
)