package com.picke.data.feature.auth.repository

import com.picke.data.common.local.PreferencesManager
import com.picke.data.common.model.toResult
import com.picke.data.common.network.TokenRefresher
import com.picke.data.common.network.apiCall
import com.picke.data.common.network.clearCachedTokens
import com.picke.data.feature.auth.datasource.AuthApi
import com.picke.data.feature.auth.model.AuthResponseDto
import com.picke.data.feature.auth.model.SocialLoginRequest
import com.picke.data.feature.auth.model.WithdrawalRequest
import com.picke.data.feature.auth.model.toDomain
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.auth.model.AuthBoard
import com.picke.domain.feature.auth.repository.AuthRepository
import io.ktor.client.HttpClient

internal class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val preferencesManager: PreferencesManager,
    private val tokenRefresher: TokenRefresher,
    private val httpClient: HttpClient
) : AuthRepository {

    override suspend fun refreshAccessToken(): Result<Unit> = apiCall {
        val staleAccessToken = preferencesManager.getAccessToken()
        val accessToken = tokenRefresher.refresh(staleAccessToken)
        if (accessToken == null) {
            Result.failure(ApiErrorException("토큰을 갱신하지 못했습니다."))
        } else {
            httpClient.clearCachedTokens()
            Result.success(Unit)
        }
    }

    override suspend fun login(
        provider: String,
        authCode: String,
        redirectUri: String
    ): Result<AuthBoard> = apiCall {
        val request = SocialLoginRequest(
            authorizationCode = authCode,
            redirectUri = redirectUri
        )
        authApi.login(provider, request)
            .toResult("로그인하지 못했습니다.")
            .map { dto ->
                saveTokens(dto)
                dto.toDomain()
            }
    }

    override suspend fun logout(): Result<Unit> = apiCall {
        authApi.logout()
            .toResult("로그아웃하지 못했습니다.")
            .map { dto ->
                if (!dto.loggedOut) throw ApiErrorException("로그아웃하지 못했습니다.")
            }
            .onSuccess { clearSavedData() }
    }

    override suspend fun withdraw(reason: String): Result<Unit> = apiCall {
        authApi.withdraw(WithdrawalRequest(reason = reason))
            .toResult("회원 탈퇴를 하지 못했습니다.")
            .map { dto ->
                if (!dto.withdrawn) throw ApiErrorException("회원 탈퇴를 하지 못했습니다.")
            }
            .onSuccess { clearSavedData() }
    }

    private fun saveTokens(dto: AuthResponseDto) {
        val accessToken = dto.accessToken
        val refreshToken = dto.refreshToken
        check(accessToken.isNotEmpty() && refreshToken.isNotEmpty()) { "인증 응답에 토큰이 없습니다." }
        preferencesManager.saveAccessToken(accessToken)
        preferencesManager.saveRefreshToken(refreshToken)
        httpClient.clearCachedTokens()
    }

    private fun clearSavedData() {
        preferencesManager.clearAll()
        httpClient.clearCachedTokens()
    }
}