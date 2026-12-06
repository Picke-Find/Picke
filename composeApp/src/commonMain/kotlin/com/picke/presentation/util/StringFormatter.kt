package com.picke.presentation.util

import kotlin.math.abs
import kotlin.math.roundToInt

private const val THOUSANDS_GROUP_SIZE = 3
private const val SECONDS_PER_MINUTE = 60
private const val SERVER_DATE_LENGTH = 10
private const val RANK_DIGITS = 2

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

fun formatSpeed(speed: Float): String {
    val hundredths = (speed * 100).roundToInt()
    val fraction = (hundredths % 100).toString().padStart(2, '0')
    return "${hundredths / 100}.$fraction".removeSuffix("0")
}

fun formatCount(count: Int): String {
    val digits = abs(count).toString()
    val grouped = digits.reversed().chunked(THOUSANDS_GROUP_SIZE).joinToString(",").reversed()
    return if (count < 0) "-$grouped" else grouped
}

fun formatRate(rate: Float): String {
    val tenths = (rate * 10).roundToInt()
    return "${tenths / 10}.${abs(tenths % 10)}"
}

fun formatMinutes(durationSeconds: Int): String = (durationSeconds / SECONDS_PER_MINUTE).toString()

fun formatDate(serverDateTime: String): String = serverDateTime.take(SERVER_DATE_LENGTH).replace('-', '.')

fun formatRank(rank: Int): String = rank.toString().padStart(RANK_DIGITS, '0')