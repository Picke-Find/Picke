package com.picke.data.common.network

import com.picke.config.AppConfig
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json

internal fun createPickeHttpClient(): HttpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
        json(PickeJson)
    }
    defaultRequest {
        url(AppConfig.API_BASE_URL)
    }
}