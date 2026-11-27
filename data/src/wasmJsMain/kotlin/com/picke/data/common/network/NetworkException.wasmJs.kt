package com.picke.data.common.network

import io.ktor.client.engine.js.JsError
import kotlinx.io.IOException

internal actual fun Throwable.toNetworkExceptionOrNull(): Exception? =
    if (this is JsError) IOException(message, this) else null