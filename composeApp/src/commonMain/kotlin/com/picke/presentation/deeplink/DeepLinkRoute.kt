package com.picke.presentation.deeplink

import com.picke.presentation.navigation.AppRoute

private const val SCHEME_SEPARATOR = "://"
private const val KAKAO_LINK_HOST = "kakaolink"
private const val PHILOSOPHER_TYPE_PATH = "recap"
private const val BATTLE_PATH = "battle"
private const val REPORT_ID_PARAMETER = "reportId"
private const val BATTLE_ID_PARAMETER = "battleId"
private const val SHARE_PATH_SEGMENT_COUNT = 2

internal fun deepLinkRoute(url: String): AppRoute? {
    val address = url.substringAfter(SCHEME_SEPARATOR, url).substringBefore('#')
    val host = address.substringBefore('/').substringBefore('?')
    val query = address.substringAfter('?', "")
    if (host == KAKAO_LINK_HOST) return kakaoLinkRoute(query)

    return shareLinkRoute(sharePath(url))
}

internal fun isShareLinkPath(url: String): Boolean {
    val linkType = sharePath(url).substringBefore('/')
    return linkType == PHILOSOPHER_TYPE_PATH || linkType == BATTLE_PATH
}

private fun sharePath(url: String): String = url.substringAfter(SCHEME_SEPARATOR, url)
    .substringBefore('#')
    .substringAfter('/', "")
    .substringBefore('?')

private fun kakaoLinkRoute(query: String): AppRoute? {
    val parameters = query.split('&').associate { parameter ->
        parameter.substringBefore('=') to parameter.substringAfter('=', "")
    }
    val reportId = parameters[REPORT_ID_PARAMETER].orEmpty()
    if (reportId.isNotEmpty()) return AppRoute.SharedPhilosopherType(reportId)

    val battleId = parameters[BATTLE_ID_PARAMETER]?.toLongOrNull() ?: return null
    return AppRoute.BattleRouting(battleId)
}

private fun shareLinkRoute(path: String): AppRoute? {
    val pathSegments = path.split('/').filter { segment -> segment.isNotEmpty() }
    if (pathSegments.size != SHARE_PATH_SEGMENT_COUNT) return null

    val (linkType, value) = pathSegments
    return when (linkType) {
        PHILOSOPHER_TYPE_PATH -> AppRoute.SharedPhilosopherType(value)

        BATTLE_PATH -> {
            val battleId = value.toLongOrNull() ?: return null
            AppRoute.BattleRouting(battleId)
        }

        else -> null
    }
}

internal fun philosopherTypeKakaoExecutionParams(shareKey: String): Map<String, String> =
    mapOf(REPORT_ID_PARAMETER to shareKey)

internal fun battleKakaoExecutionParams(battleId: Long): Map<String, String> =
    mapOf(BATTLE_ID_PARAMETER to battleId.toString())