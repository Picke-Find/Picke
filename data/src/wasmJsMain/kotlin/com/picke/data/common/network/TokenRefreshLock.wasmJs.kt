package com.picke.data.common.network

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.await
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.js.Promise

private const val TOKEN_REFRESH_LOCK_NAME = "picke_token_refresh"

private val tokenRefreshMutex = Mutex()

private fun isWebLocksSupported(): Boolean = js("!!window.navigator.locks")

private fun requestWebLock(name: String): Promise<JsAny> = js(
    """new Promise((acquired) => {
        window.navigator.locks.request(name, () => new Promise((release) => acquired(release)));
    })"""
)

private fun releaseWebLock(release: JsAny): Unit = js("release()")

private fun releaseWebLockWhenAcquired(lockRequest: Promise<JsAny>): Unit =
    js("lockRequest.then((release) => release())")

internal actual suspend fun <T> withTokenRefreshLock(action: suspend () -> T): T {
    if (!isWebLocksSupported()) return tokenRefreshMutex.withLock { action() }

    val lockRequest = requestWebLock(TOKEN_REFRESH_LOCK_NAME)
    val release = try {
        lockRequest.await<JsAny>()
    } catch (e: CancellationException) {
        releaseWebLockWhenAcquired(lockRequest)
        throw e
    }
    try {
        return action()
    } finally {
        releaseWebLock(release)
    }
}