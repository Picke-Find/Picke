package com.picke.presentation.ui.home.component.attendance

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeBottomSheetDragHandle
import com.picke.presentation.ui.home.model.AttendanceUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.attendance_earned_points
import com.picke.resources.attendance_subtitle
import com.picke.resources.attendance_subtitle_streak_achieved
import com.picke.resources.attendance_title
import com.picke.resources.attendance_title_streak_achieved
import com.picke.resources.ic_point_coin
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object AttendanceCheckBottomSheetDimens {
    val sheetCornerRadius = 26.dp
    val dragHandleBottomSpacing = 10.dp
    val boxCornerRadius = 6.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceCheckBottomSheet(
    attendance: AttendanceUiModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = AttendanceCheckBottomSheetDimens.sheetCornerRadius,
            topEnd = AttendanceCheckBottomSheetDimens.sheetCornerRadius
        ),
        containerColor = PickeTheme.colors.colorSurfaceWhite,
        dragHandle = {
            PickeBottomSheetDragHandle(
                modifier = Modifier.padding(
                    top = SpacingTokens.s16,
                    bottom = AttendanceCheckBottomSheetDimens.dragHandleBottomSpacing
                ),
                color = PickeTheme.colors.gray50
            )
        }
    ) {
        AttendanceCheckSheetBody(attendance = attendance)
    }
}

@Composable
private fun AttendanceCheckSheetBody(
    attendance: AttendanceUiModel,
    modifier: Modifier = Modifier
) {
    val boxShape = RoundedCornerShape(AttendanceCheckBottomSheetDimens.boxCornerRadius)
    val title = if (attendance.isStreakAchieved) {
        stringResource(Res.string.attendance_title_streak_achieved)
    } else {
        stringResource(Res.string.attendance_title)
    }
    val subtitle = if (attendance.isStreakAchieved) {
        stringResource(
            Res.string.attendance_subtitle_streak_achieved,
            attendance.streakRewardPoints
        )
    } else {
        stringResource(Res.string.attendance_subtitle)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16)
            .padding(top = SpacingTokens.s20)
            .navigationBarsPadding()
            .padding(bottom = SpacingTokens.s40),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = PickeTheme.colors.textDefault,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.headingXl
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s6))
        Text(
            text = subtitle,
            color = PickeTheme.colors.textBody,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmRegular
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = PickeTheme.colors.beige100, shape = boxShape)
                .border(
                    width = ComponentNumberTokens.borderWidthRegular,
                    color = PickeTheme.colors.gray50,
                    shape = boxShape
                )
                .padding(
                    start = SpacingTokens.s20,
                    top = SpacingTokens.s20,
                    end = SpacingTokens.s20,
                    bottom = SpacingTokens.s24
                ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s24)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AttendanceStreakBadge(
                    consecutiveDays = attendance.consecutiveDays,
                    isStreakAchieved = attendance.isStreakAchieved
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            Res.string.attendance_earned_points,
                            attendance.earnedPoints
                        ),
                        color = PickeTheme.colors.textSubtler,
                        style = PickeTheme.typography.bodySmMedium
                    )
                    Image(
                        painter = painterResource(Res.drawable.ic_point_coin),
                        contentDescription = null,
                        modifier = Modifier.size(ComponentNumberTokens.iconSm)
                    )
                }
            }

            AttendanceWeekRow(days = attendance.days)
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        AttendanceRewardFooter(
            isStreakAchieved = attendance.isStreakAchieved,
            streakRewardPoints = attendance.streakRewardPoints
        )
    }
}

@Preview(name = "연속 출석 중", showBackground = true)
@Composable
private fun AttendanceCheckSheetBodyPreview() {
    PickeTheme {
        AttendanceCheckSheetBody(attendance = DummyData.dummyAttendance)
    }
}

@Preview(name = "결석이 있는 주", showBackground = true)
@Composable
private fun AttendanceCheckSheetBodyMissedPreview() {
    PickeTheme {
        AttendanceCheckSheetBody(attendance = DummyData.dummyAttendanceMissed)
    }
}

@Preview(name = "7일 달성", showBackground = true)
@Composable
private fun AttendanceCheckSheetBodyAchievedPreview() {
    PickeTheme {
        AttendanceCheckSheetBody(attendance = DummyData.dummyAttendanceAchieved)
    }
}

@Preview(name = "시트", showBackground = true, showSystemUi = true)
@Composable
private fun AttendanceCheckBottomSheetPreview() {
    PickeTheme {
        AttendanceCheckBottomSheet(
            attendance = DummyData.dummyAttendance,
            onDismiss = {}
        )
    }
}