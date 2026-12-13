package com.picke.presentation.util

internal fun encodeUriComponent(value: String): String = js("encodeURIComponent(value)")

internal fun decodeUriComponent(value: String): String = js("decodeURIComponent(value)")

internal fun saveSessionValue(key: String, value: String): Unit =
    js("window.sessionStorage.setItem(key, value)")

internal fun readSessionValue(key: String): String =
    js("window.sessionStorage.getItem(key) || ''")

internal fun removeSessionValue(key: String): Unit = js("window.sessionStorage.removeItem(key)")

internal fun locationHref(): String = js("window.location.href")

internal fun replacePath(path: String): Unit = js("window.history.replaceState(null, '', path)")