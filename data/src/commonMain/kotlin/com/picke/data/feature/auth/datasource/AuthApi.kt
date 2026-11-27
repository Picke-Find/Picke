package com.picke.data.feature.auth.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.common.network.AUTH_LOGIN_PATH
import com.picke.data.feature.auth.model.AuthResponseDto
import com.picke.data.feature.auth.model.LogoutResponseDto
import com.picke.data.feature.auth.model.SocialLoginRequest
import com.picke.data.feature.auth.model.WithdrawalRequest
import com.picke.data.feature.auth.model.WithdrawnResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class AuthApi(
    private val httpClient: HttpClient
) {

    suspend fun login(
        provider: String,
        request: SocialLoginRequest
    ): BaseResponse<AuthResponseDto> = httpClient.post("$AUTH_LOGIN_PATH/$provider") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()

    suspend fun logout(): BaseResponse<LogoutResponseDto> =
        httpClient.post("api/v1/auth/logout").body()

    suspend fun withdraw(
        request: WithdrawalRequest
    ): BaseResponse<WithdrawnResponseDto> = httpClient.delete("api/v1/me") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()
}