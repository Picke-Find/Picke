package com.picke.presentation.ui.home.component.attendance

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.attendance_streak_achieved
import com.picke.resources.attendance_streak_progress
import com.picke.resources.ic_point_fire
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AttendanceStreakBadge(
    consecutiveDays: Int,
    isStreakAchieved: Boolean,
    modifier: Modifier = Modifier
) {
    val textRes = if (isStreakAchieved) {
        Res.string.attendance_streak_achieved
    } else {
        Res.string.attendance_streak_progress
    }

    Row(
        modifier = modifier
            .background(
                color = PickeTheme.colors.secondary100,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
            .padding(horizontal = SpacingTokens.s6, vertical = SpacingTokens.s2),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_point_fire),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm)
        )
        Text(
            text = stringResource(textRes, consecutiveDays),
            color = PickeTheme.colors.textPrimary,
            style = PickeTheme.typography.bodySmSemiBold
        )
    }
}

@Preview(name = "연속 출석 중", showBackground = true)
@Composable
private fun AttendanceStreakBadgePreview() {
    PickeTheme {
        AttendanceStreakBadge(
            consecutiveDays = 2,
            isStreakAchieved = false
        )
    }
}

@Preview(name = "7일 달성", showBackground = true)
@Composable
private fun AttendanceStreakBadgeAchievedPreview() {
    PickeTheme {
        AttendanceStreakBadge(
            consecutiveDays = 7,
            isStreakAchieved = true
        )
    }
}