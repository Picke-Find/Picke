package com.picke.data.feature.auth.model

import com.picke.domain.feature.auth.model.AuthBoard
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("user_tag") val userTag: String,
    val status: String,
    @SerialName("new_user") val isNewUser: Boolean
)

@Serializable
data class SocialLoginRequest(
    val authorizationCode: String,
    val redirectUri: String
)

@Serializable
data class LogoutResponseDto(
    @SerialName("logged_out") val loggedOut: Boolean
)

@Serializable
data class WithdrawalRequest(
    val reason: String
)

@Serializable
data class WithdrawnResponseDto(
    val withdrawn: Boolean
)

fun AuthResponseDto.toDomain(): AuthBoard {
    return AuthBoard(
        accessToken = accessToken,
        refreshToken = refreshToken,
        userTag = userTag,
        isNewUser = isNewUser,
        status = status
    )
}