package com.picke.presentation.ui.todaybattle.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_clock
import com.picke.resources.today_battle_duration_minutes
import com.picke.resources.today_battle_duration_minutes_seconds
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val SECONDS_PER_MINUTE = 60

private object TodayBattleDurationChipDimens {
    val horizontalPadding = 13.dp
    val verticalPadding = 7.dp
}

@Composable
fun TodayBattleDurationChip(
    audioDuration: Int,
    modifier: Modifier = Modifier
) {
    val minutes = audioDuration / SECONDS_PER_MINUTE
    val seconds = audioDuration % SECONDS_PER_MINUTE
    val durationText = if (seconds == 0) {
        stringResource(Res.string.today_battle_duration_minutes, minutes)
    } else {
        stringResource(Res.string.today_battle_duration_minutes_seconds, minutes, seconds)
    }

    Row(
        modifier = modifier
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderGrayDark,
                shape = RoundedCornerShape(RadiusTokens.default)
            )
            .padding(
                horizontal = TodayBattleDurationChipDimens.horizontalPadding,
                vertical = TodayBattleDurationChipDimens.verticalPadding
            ),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_clock),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = PickeTheme.colors.colorTextMuted
        )
        Text(
            text = durationText,
            color = PickeTheme.colors.colorTextMuted,
            style = PickeTheme.typography.bodyXxsSemiBold
        )
    }
}

@Preview(name = "분·초")
@Composable
private fun TodayBattleDurationChipPreview() {
    PickeTheme {
        TodayBattleDurationChip(audioDuration = 270)
    }
}

@Preview(name = "분만")
@Composable
private fun TodayBattleDurationChipMinutesPreview() {
    PickeTheme {
        TodayBattleDurationChip(audioDuration = 240)
    }
}