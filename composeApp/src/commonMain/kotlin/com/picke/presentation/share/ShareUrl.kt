package com.picke.presentation.share

import com.picke.config.AppConfig

private const val PHILOSOPHER_TYPE_SHARE_PATH = "recap/"

fun philosopherTypeShareUrl(shareKey: String): String =
    "${AppConfig.WEB_BASE_URL}$PHILOSOPHER_TYPE_SHARE_PATH$shareKey"