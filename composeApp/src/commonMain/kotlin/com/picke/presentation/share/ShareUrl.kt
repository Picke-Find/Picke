package com.picke.presentation.share

import com.picke.config.AppConfig

private const val PHILOSOPHER_TYPE_SHARE_PATH = "recap/"
private const val BATTLE_SHARE_PATH = "battle/"

fun philosopherTypeShareUrl(shareKey: String): String =
    "${AppConfig.WEB_BASE_URL}$PHILOSOPHER_TYPE_SHARE_PATH$shareKey"

fun battleShareUrl(battleId: Long): String = "${AppConfig.WEB_BASE_URL}$BATTLE_SHARE_PATH$battleId"