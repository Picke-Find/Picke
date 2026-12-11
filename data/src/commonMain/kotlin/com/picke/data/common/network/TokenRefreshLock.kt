package com.picke.data.common.network

internal expect suspend fun <T> withTokenRefreshLock(action: suspend () -> T): T