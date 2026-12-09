package com.picke.presentation.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private const val SERVER_UTC_OFFSET_HOURS = 9

fun parseServerLocalDateTime(raw: String): LocalDateTime? =
    LocalDateTime.Formats.ISO.parseOrNull(raw) ?: Instant.parseOrNull(raw)
        ?.toLocalDateTime(UtcOffset(hours = SERVER_UTC_OFFSET_HOURS).asTimeZone())

fun formatServerLocalDateTime(dateTime: LocalDateTime): String =
    dateTime.format(LocalDateTime.Formats.ISO)