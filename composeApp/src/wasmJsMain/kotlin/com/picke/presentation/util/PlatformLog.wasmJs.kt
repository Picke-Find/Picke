package com.picke.presentation.util

actual fun logDebug(tag: String, message: String) {
    consoleLog("[$tag] $message")
}

private fun consoleLog(message: String): Unit = js("console.log(message)")