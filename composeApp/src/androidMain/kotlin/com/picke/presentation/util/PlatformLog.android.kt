package com.picke.presentation.util

import android.util.Log

private const val MAX_LOG_LENGTH = 4000

actual fun logDebug(tag: String, message: String) {
    message.chunked(MAX_LOG_LENGTH).forEach { chunk -> Log.d(tag, chunk) }
}