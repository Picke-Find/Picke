package com.picke.presentation.ui.login.model

data class LoginUiState(
    val isLoading: Boolean = false,
    val isRequesting: Boolean = false,
    val isNewUser: Boolean? = null
) {
    val isProgressVisible: Boolean
        get() = isLoading || isRequesting
}