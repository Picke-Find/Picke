package com.picke.presentation.ui.home.component.attendance

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.home.model.AttendanceDayUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.attendance_day_points
import com.picke.resources.attendance_days
import com.picke.resources.ic_point_gift
import com.picke.resources.ic_x
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private object AttendanceWeekRowDimens {
    val dashLength = 4.dp
    val dashGap = 3.dp
}

@Composable
fun AttendanceWeekRow(
    days: List<AttendanceDayUiModel>,
    modifier: Modifier = Modifier
) {
    val dayLabels = stringArrayResource(Res.array.attendance_days)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEachIndexed { index, day ->
            AttendanceDayCell(
                label = dayLabels.getOrNull(index).orEmpty(),
                day = day
            )
        }
    }
}

@Composable
private fun AttendanceDayCell(
    label: String,
    day: AttendanceDayUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = PickeTheme.colors.gray600,
            style = PickeTheme.typography.bodySmMedium
        )

        when (day) {
            is AttendanceDayUiModel.Attended -> {
                Box(
                    modifier = Modifier
                        .size(ComponentNumberTokens.avatarSm)
                        .background(color = PickeTheme.colors.primary500, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.attendance_day_points, day.points),
                        color = PickeTheme.colors.beige50,
                        style = PickeTheme.typography.captionLgMedium
                    )
                }
            }

            AttendanceDayUiModel.Missed -> {
                Box(
                    modifier = Modifier
                        .size(ComponentNumberTokens.avatarSm)
                        .background(color = PickeTheme.colors.beige600, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_x),
                        contentDescription = null,
                        modifier = Modifier.size(ComponentNumberTokens.iconXs),
                        tint = PickeTheme.colors.beige900
                    )
                }
            }

            AttendanceDayUiModel.Upcoming -> {
                Box(
                    modifier = Modifier
                        .size(ComponentNumberTokens.avatarSm)
                        .dashedCircleBorder(PickeTheme.colors.beige700)
                )
            }

            AttendanceDayUiModel.Reward -> {
                Box(
                    modifier = Modifier
                        .size(ComponentNumberTokens.avatarSm)
                        .background(color = PickeTheme.colors.beige50, shape = CircleShape)
                        .dashedCircleBorder(PickeTheme.colors.beige700),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_point_gift),
                        contentDescription = null,
                        modifier = Modifier.size(ComponentNumberTokens.iconMd)
                    )
                }
            }
        }
    }
}

private fun Modifier.dashedCircleBorder(color: Color): Modifier = drawBehind {
    val strokeWidth = ComponentNumberTokens.borderWidthRegular.toPx()
    val dashLength = AttendanceWeekRowDimens.dashLength.toPx()
    val dashGap = AttendanceWeekRowDimens.dashGap.toPx()
    val radius = (size.minDimension - strokeWidth) / 2

    drawCircle(
        color = color,
        radius = radius,
        style = Stroke(
            width = strokeWidth,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength, dashGap))
        )
    )
}

@Preview(name = "연속 출석 중", showBackground = true)
@Composable
private fun AttendanceWeekRowPreview() {
    PickeTheme {
        AttendanceWeekRow(days = DummyData.dummyAttendance.days)
    }
}

@Preview(name = "결석이 있는 주", showBackground = true)
@Composable
private fun AttendanceWeekRowMissedPreview() {
    PickeTheme {
        AttendanceWeekRow(days = DummyData.dummyAttendanceMissed.days)
    }
}