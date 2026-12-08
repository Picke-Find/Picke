package com.picke.presentation.ui.classroom.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.picke.presentation.util.formatDeadline
import com.picke.resources.Res
import com.picke.resources.day_of_week_names
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.stringArrayResource

@Composable
fun rememberClassDeadlineText(deadline: LocalDateTime?): String {
    val dayOfWeekNames = stringArrayResource(Res.array.day_of_week_names)

    return remember(deadline, dayOfWeekNames) {
        if (deadline != null && dayOfWeekNames.isNotEmpty()) formatDeadline(deadline, dayOfWeekNames) else ""
    }
}