package com.picke.presentation.util

import platform.Foundation.NSLog

actual fun logDebug(tag: String, message: String) {
    val logMessage = "[$tag] $message".replace("%", "%%")
    NSLog(logMessage)
}