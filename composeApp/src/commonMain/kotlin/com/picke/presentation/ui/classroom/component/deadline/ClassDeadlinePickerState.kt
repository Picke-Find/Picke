package com.picke.presentation.ui.classroom.component.deadline

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.time.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

private const val DATE_RANGE_DAYS = 365
private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60
private const val MINUTE_DIGITS = 2

class ClassDeadlinePickerState(
    private val today: LocalDate,
    private val minDeadline: LocalDateTime,
    dateIndex: Int,
    hour: Int,
    minute: Int
) {
    var dateIndex by mutableIntStateOf(dateIndex)
        private set

    var hour by mutableIntStateOf(hour)
        private set

    var minute by mutableIntStateOf(minute)
        private set

    val minHour: Int
        get() = if (dateIndex == 0) minDeadline.hour else 0

    val minMinute: Int
        get() = if (dateIndex == 0 && hour == minDeadline.hour) minDeadline.minute else 0

    val hourLabels: List<String> = List(HOURS_PER_DAY) { it.toString() }

    val minuteLabels: List<String> = List(MINUTES_PER_HOUR) {
        it.toString().padStart(MINUTE_DIGITS, '0')
    }

    val selectedDeadline: LocalDateTime
        get() {
            val date = today.plus(DatePeriod(days = dateIndex))
            val selected = LocalDateTime(date, LocalTime(hour = hour, minute = minute))
            return maxOf(selected, minDeadline)
        }

    fun dates(): List<LocalDate> = List(DATE_RANGE_DAYS) { offset ->
        today.plus(DatePeriod(days = offset))
    }

    fun selectDate(index: Int) {
        dateIndex = index
        clampToMinDeadline()
    }

    fun selectHour(value: Int) {
        hour = value
        clampToMinDeadline()
    }

    fun selectMinute(value: Int) {
        minute = value
        clampToMinDeadline()
    }

    private fun clampToMinDeadline() {
        val clamped = selectedDeadline
        hour = clamped.hour
        minute = clamped.minute
    }

    companion object {
        fun of(deadline: LocalDateTime, now: LocalDateTime): ClassDeadlinePickerState {
            val today = now.date
            val minDeadline = LocalDateTime(today, LocalTime(hour = now.hour, minute = now.minute))
            val initialDeadline = maxOf(deadline, minDeadline)
            val maxDateIndex = DATE_RANGE_DAYS - 1
            return ClassDeadlinePickerState(
                today = today,
                minDeadline = minDeadline,
                dateIndex = today.daysUntil(initialDeadline.date).coerceIn(0, maxDateIndex),
                hour = initialDeadline.hour,
                minute = initialDeadline.minute
            )
        }

        val Saver: Saver<ClassDeadlinePickerState, Any> = listSaver(
            save = { state ->
                listOf(
                    state.today.toString(),
                    state.minDeadline.toString(),
                    state.dateIndex,
                    state.hour,
                    state.minute
                )
            },
            restore = { saved ->
                ClassDeadlinePickerState(
                    today = LocalDate.parse(saved[0] as String),
                    minDeadline = LocalDateTime.parse(saved[1] as String),
                    dateIndex = saved[2] as Int,
                    hour = saved[3] as Int,
                    minute = saved[4] as Int
                )
            }
        )
    }
}

@Composable
fun rememberClassDeadlinePickerState(deadline: LocalDateTime): ClassDeadlinePickerState =
    rememberSaveable(saver = ClassDeadlinePickerState.Saver) {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        ClassDeadlinePickerState.of(deadline = deadline, now = now)
    }