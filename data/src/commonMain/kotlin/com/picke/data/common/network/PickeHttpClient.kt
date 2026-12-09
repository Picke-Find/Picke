package com.picke.data.common.network

import com.picke.data.common.local.PreferencesManager
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.statement.request
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json

internal const val AUTH_LOGIN_PATH = "api/v1/auth/login"
internal const val AUTH_REFRESH_PATH = "api/v1/auth/refresh"

internal fun createPickeHttpClient(
    baseUrl: String,
    preferencesManager: PreferencesManager,
    tokenRefresher: TokenRefresher,
    httpLogger: ((String) -> Unit)?
): HttpClient {
    val baseHost = Url(baseUrl).host
    return HttpClient {
        expectSuccess = true
        install(ContentNegotiation) {
            json(PickeJson)
        }
        install(HttpTimeout)
        install(Auth) {
            bearer {
                loadTokens {
                    val accessToken = preferencesManager.getAccessToken()
                    if (accessToken.isNullOrEmpty()) {
                        null
                    } else {
                        BearerTokens(accessToken, preferencesManager.getRefreshToken())
                    }
                }
                refreshTokens {
                    if (response.request.url.encodedPath.isTokenFreePath()) {
                        null
                    } else {
                        tokenRefresher.refresh(oldTokens?.accessToken)?.let { accessToken ->
                            BearerTokens(accessToken, preferencesManager.getRefreshToken())
                        }
                    }
                }
                sendWithoutRequest { request ->
                    request.url.host == baseHost && !request.url.encodedPath.isTokenFreePath()
                }
            }
        }
        defaultRequest {
            url(baseUrl)
        }
        if (httpLogger != null) {
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        httpLogger(message)
                    }
                }
                level = LogLevel.BODY
                sanitizeHeader { header -> header == HttpHeaders.Authorization }
                filter { request -> !request.url.encodedPath.isTokenFreePath() }
            }
        }
    }
}

internal fun HttpClient.clearCachedTokens() {
    authProvider<BearerAuthProvider>()?.clearToken()
}

private fun String.isTokenFreePath(): Boolean =
    contains(AUTH_LOGIN_PATH) || contains(AUTH_REFRESH_PATH)