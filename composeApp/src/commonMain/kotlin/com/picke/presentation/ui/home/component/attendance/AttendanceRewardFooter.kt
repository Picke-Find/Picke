package com.picke.presentation.ui.home.component.attendance

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.attendance_caption
import com.picke.resources.attendance_caption_streak_achieved
import com.picke.resources.attendance_reward
import com.picke.resources.attendance_reward_achieved
import com.picke.resources.ic_point_gift
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object AttendanceRewardFooterDimens {
    val badgeCornerRadius = 6.dp
    val badgeHorizontalPadding = 10.dp
    val badgeIconSpacing = 5.dp
    val captionTopSpacing = 10.dp
}

@Composable
fun AttendanceRewardFooter(
    isStreakAchieved: Boolean,
    streakRewardPoints: Int,
    modifier: Modifier = Modifier
) {
    val badgeShape = RoundedCornerShape(AttendanceRewardFooterDimens.badgeCornerRadius)
    val rewardText = if (isStreakAchieved) {
        stringResource(Res.string.attendance_reward_achieved)
    } else {
        stringResource(Res.string.attendance_reward, streakRewardPoints)
    }
    val captionRes = if (isStreakAchieved) {
        Res.string.attendance_caption_streak_achieved
    } else {
        Res.string.attendance_caption
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AttendanceRewardFooterDimens.captionTopSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .background(color = PickeTheme.colors.beige200, shape = badgeShape)
                .border(
                    width = ComponentNumberTokens.borderWidthRegular,
                    color = PickeTheme.colors.primary50,
                    shape = badgeShape
                )
                .padding(
                    horizontal = AttendanceRewardFooterDimens.badgeHorizontalPadding,
                    vertical = SpacingTokens.s6
                ),
            horizontalArrangement = Arrangement.spacedBy(AttendanceRewardFooterDimens.badgeIconSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_point_gift),
                contentDescription = null,
                modifier = Modifier.size(ComponentNumberTokens.iconMd)
            )
            Text(
                text = rewardText,
                color = PickeTheme.colors.primary900,
                style = PickeTheme.typography.bodySmMedium
            )
        }

        Text(
            text = stringResource(captionRes),
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.captionLgRegular
        )
    }
}

@Preview(name = "연속 출석 중", showBackground = true)
@Composable
private fun AttendanceRewardFooterPreview() {
    PickeTheme {
        AttendanceRewardFooter(
            isStreakAchieved = false,
            streakRewardPoints = 7
        )
    }
}

@Preview(name = "7일 달성", showBackground = true)
@Composable
private fun AttendanceRewardFooterAchievedPreview() {
    PickeTheme {
        AttendanceRewardFooter(
            isStreakAchieved = true,
            streakRewardPoints = 7
        )
    }
}