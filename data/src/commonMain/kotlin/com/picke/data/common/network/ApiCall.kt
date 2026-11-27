package com.picke.data.common.network

import com.picke.data.common.error.toReportedFailure
import com.picke.data.common.model.BaseResponse
import com.picke.domain.common.exception.ApiErrorException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import kotlin.coroutines.cancellation.CancellationException

internal suspend inline fun <T> apiCall(block: () -> Result<T>): Result<T> = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: ResponseException) {
    e.toApiErrorException().toReportedFailure()
} catch (e: Exception) {
    e.toReportedFailure()
} catch (e: Throwable) {
    (e.toNetworkExceptionOrNull() ?: throw e).toReportedFailure()
}

internal suspend fun ResponseException.toApiErrorException(): Exception {
    val error = try {
        PickeJson.decodeFromString<BaseResponse<JsonElement>>(response.bodyAsText()).error
    } catch (e: CancellationException) {
        throw e
    } catch (_: SerializationException) {
        null
    } catch (_: IOException) {
        null
    }

    return if (error == null) {
        this
    } else {
        ApiErrorException(error.message ?: response.status.description, error.code)
    }
}