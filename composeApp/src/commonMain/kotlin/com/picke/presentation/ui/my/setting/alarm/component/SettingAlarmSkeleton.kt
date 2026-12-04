package com.picke.presentation.ui.my.setting.alarm.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.my.setting.alarm.model.NotificationSetting
import com.picke.presentation.ui.my.setting.alarm.model.NotificationSettingCategory
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object SettingAlarmSkeletonDimens {
    val categoryWidth = 90.dp
    val categoryHeight = 17.dp
    val titleWidth = 120.dp
    val titleHeight = 18.dp
    val descriptionWidth = 200.dp
    val descriptionHeight = 15.dp
    val toggleWidth = 40.dp
    val toggleHeight = 24.dp
}

@Composable
fun SettingAlarmSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        NotificationSettingCategory.entries.forEach { category ->
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                PickeSkeletonLine(
                    width = SettingAlarmSkeletonDimens.categoryWidth,
                    height = SettingAlarmSkeletonDimens.categoryHeight
                )

                Column {
                    NotificationSetting.of(category).forEach {
                        AlarmSettingItemSkeleton()
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmSettingItemSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SpacingTokens.s16),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
        ) {
            PickeSkeletonLine(
                width = SettingAlarmSkeletonDimens.titleWidth,
                height = SettingAlarmSkeletonDimens.titleHeight
            )
            PickeSkeletonLine(
                width = SettingAlarmSkeletonDimens.descriptionWidth,
                height = SettingAlarmSkeletonDimens.descriptionHeight
            )
        }

        Spacer(
            modifier = Modifier
                .size(
                    width = SettingAlarmSkeletonDimens.toggleWidth,
                    height = SettingAlarmSkeletonDimens.toggleHeight
                )
                .clip(RoundedCornerShape(RadiusTokens.max))
                .shimmer()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingAlarmSkeletonPreview() {
    PickeTheme {
        SettingAlarmSkeleton()
    }
}