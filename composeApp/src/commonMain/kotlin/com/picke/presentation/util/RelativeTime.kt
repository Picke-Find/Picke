package com.picke.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.picke.resources.Res
import com.picke.resources.relative_time_days
import com.picke.resources.relative_time_hours
import com.picke.resources.relative_time_just_now
import com.picke.resources.relative_time_minutes
import com.picke.resources.relative_time_months
import com.picke.resources.relative_time_one_month
import com.picke.resources.relative_time_weeks
import com.picke.resources.relative_time_years
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

private const val SERVER_UTC_OFFSET = "+09:00"
private const val DATE_LENGTH = 10
private const val MINUTES_PER_HOUR = 60
private const val HOURS_PER_DAY = 24
private const val DAYS_PER_WEEK = 7
private const val DAYS_PER_MONTH = 30
private const val DAYS_PER_YEAR = 365
private const val WEEK_UNIT_MAX_DAYS = 35
private const val MAX_MONTHS = 11

@Composable
fun relativeTimeText(serverDateTime: String): String {
    val elapsed = remember(serverDateTime) {
        parseServerDateTime(serverDateTime)?.let { createdAt -> Clock.System.now() - createdAt }
    }

    return if (elapsed != null) elapsedTimeText(elapsed) else serverDateTime
}

@Composable
private fun elapsedTimeText(elapsed: Duration): String {
    val minutes = elapsed.inWholeMinutes.toInt()
    val hours = elapsed.inWholeHours.toInt()
    val days = elapsed.inWholeDays.toInt()

    return when {
        minutes < 1 -> stringResource(Res.string.relative_time_just_now)

        minutes < MINUTES_PER_HOUR -> stringResource(Res.string.relative_time_minutes, minutes)

        hours < HOURS_PER_DAY -> stringResource(Res.string.relative_time_hours, hours)

        days < DAYS_PER_WEEK -> stringResource(Res.string.relative_time_days, days)

        days < WEEK_UNIT_MAX_DAYS -> {
            val weeks = days / DAYS_PER_WEEK
            stringResource(Res.string.relative_time_weeks, weeks)
        }

        days < DAYS_PER_MONTH * 2 -> stringResource(Res.string.relative_time_one_month)

        days < DAYS_PER_YEAR -> {
            val months = (days / DAYS_PER_MONTH).coerceAtMost(MAX_MONTHS)
            stringResource(Res.string.relative_time_months, months)
        }

        else -> {
            val years = days / DAYS_PER_YEAR
            stringResource(Res.string.relative_time_years, years)
        }
    }
}

private fun parseServerDateTime(raw: String): Instant? {
    if (raw.isBlank()) return null

    val time = raw.substringAfter('T', "")
    val hasOffset = raw.endsWith('Z') || time.contains('+') || time.contains('-')
    val dateTime = if (hasOffset) raw else "$raw$SERVER_UTC_OFFSET"
    val startOfDay = "${raw.take(DATE_LENGTH)}T00:00:00$SERVER_UTC_OFFSET"

    return Instant.parseOrNull(dateTime) ?: Instant.parseOrNull(startOfDay)
}