package com.picke.data.common.network

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val tokenRefreshMutex = Mutex()

internal actual suspend fun <T> withTokenRefreshLock(action: suspend () -> T): T =
    tokenRefreshMutex.withLock { action() }