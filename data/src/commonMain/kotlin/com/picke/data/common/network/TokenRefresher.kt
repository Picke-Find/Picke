package com.picke.data.common.network

import com.picke.data.common.local.PreferencesManager
import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.auth.model.AuthResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class TokenRefresher(
    baseUrl: String,
    private val preferencesManager: PreferencesManager
) {

    private val refreshClient = HttpClient {
        install(ContentNegotiation) {
            json(PickeJson)
        }
        defaultRequest {
            url(baseUrl)
        }
    }

    private val mutex = Mutex()
    private var rejectedRefreshToken: String? = null

    suspend fun refresh(staleAccessToken: String?): String? = mutex.withLock {
        val savedAccessToken = preferencesManager.getAccessToken()
        if (!savedAccessToken.isNullOrEmpty() && savedAccessToken != staleAccessToken) {
            return@withLock savedAccessToken
        }

        val refreshToken = preferencesManager.getRefreshToken()
        if (refreshToken.isNullOrEmpty() || refreshToken == rejectedRefreshToken) {
            return@withLock null
        }

        val refreshResponse = refreshClient.post(AUTH_REFRESH_PATH) {
            header(REFRESH_TOKEN_HEADER, refreshToken)
        }
        if (!refreshResponse.status.isSuccess()) {
            if (refreshResponse.status == HttpStatusCode.Unauthorized) {
                rejectedRefreshToken = refreshToken
            }
            return@withLock null
        }

        val parsed = refreshResponse.body<BaseResponse<AuthResponseDto>>()
        val newAccessToken = parsed.data?.accessToken
        val newRefreshToken = parsed.data?.refreshToken
        if (parsed.statusCode == 200 && !newAccessToken.isNullOrEmpty() && !newRefreshToken.isNullOrEmpty()) {
            preferencesManager.saveAccessToken(newAccessToken)
            preferencesManager.saveRefreshToken(newRefreshToken)
            newAccessToken
        } else {
            null
        }
    }

    private companion object {
        const val REFRESH_TOKEN_HEADER = "X-Refresh-Token"
    }
}