package com.picke.data.common.error

internal fun <T> Throwable.toReportedFailure(): Result<T> = Result.failure(this)