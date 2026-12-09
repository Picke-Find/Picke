package com.picke.presentation.ui.classroom.component.deadline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.component.ClassBottomSheet
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_deadline_sheet_confirm
import com.picke.resources.class_deadline_sheet_date
import com.picke.resources.class_deadline_sheet_today
import com.picke.resources.day_of_week_short_names
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassDeadlineSheet(
    deadline: LocalDateTime,
    onConfirm: (LocalDateTime) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClassBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        ClassDeadlineSheetContent(
            pickerState = rememberClassDeadlinePickerState(deadline),
            onConfirm = onConfirm,
            modifier = Modifier.padding(horizontal = SpacingTokens.s16)
        )
    }
}

@Composable
private fun ClassDeadlineSheetContent(
    pickerState: ClassDeadlinePickerState,
    onConfirm: (LocalDateTime) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateLabels = rememberDateLabels(pickerState)

    Column(
        modifier = modifier.padding(bottom = SpacingTokens.s24),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        ClassWheelPickerGroup {
            ClassWheelPicker(
                items = dateLabels,
                selectedIndex = pickerState.dateIndex,
                onSelectedIndexChange = pickerState::selectDate,
                modifier = Modifier.weight(2f),
                textAlign = TextAlign.End
            )

            ClassWheelPicker(
                items = pickerState.hourLabels,
                selectedIndex = pickerState.hour,
                onSelectedIndexChange = pickerState::selectHour,
                modifier = Modifier.weight(1f),
                minIndex = pickerState.minHour
            )

            ClassWheelPicker(
                items = pickerState.minuteLabels,
                selectedIndex = pickerState.minute,
                onSelectedIndexChange = pickerState::selectMinute,
                modifier = Modifier.weight(1f),
                minIndex = pickerState.minMinute,
                textAlign = TextAlign.Start
            )
        }

        PickeButton(
            text = stringResource(Res.string.class_deadline_sheet_confirm),
            onClick = { onConfirm(pickerState.selectedDeadline) }
        )
    }
}

@Composable
private fun rememberDateLabels(pickerState: ClassDeadlinePickerState): List<String> {
    val todayLabel = stringResource(Res.string.class_deadline_sheet_today)
    val dayOfWeekNames = stringArrayResource(Res.array.day_of_week_short_names)
    val dateFormat = stringResource(Res.string.class_deadline_sheet_date)

    return remember(pickerState, todayLabel, dayOfWeekNames, dateFormat) {
        pickerState.dates().mapIndexed { index, date ->
            if (index == 0 || dayOfWeekNames.isEmpty()) return@mapIndexed todayLabel

            val dayOfWeekIndex = date.dayOfWeek.isoDayNumber - 1
            dateFormat
                .replace($$"%1$d", date.month.number.toString())
                .replace($$"%2$d", date.day.toString())
                .replace($$"%3$s", dayOfWeekNames[dayOfWeekIndex])
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassDeadlineSheetContentPreview() {
    val deadline = LocalDateTime(year = 2026, month = 12, day = 31, hour = 14, minute = 0)

    PickeTheme {
        ClassDeadlineSheetContent(
            pickerState = rememberClassDeadlinePickerState(deadline),
            onConfirm = {},
            modifier = Modifier
                .background(PickeTheme.colors.colorBackgroundWhite)
                .padding(horizontal = SpacingTokens.s16)
        )
    }
}