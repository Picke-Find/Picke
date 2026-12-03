package com.picke.presentation.ui.my.setting.alarm.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.setting_alarm_new_battle_desc
import com.picke.resources.setting_alarm_new_battle_title
import org.jetbrains.compose.resources.stringResource

private object AlarmSettingItemDimens {
    val toggleWidth = 40.dp
    val toggleHeight = 24.dp
    val thumbSize = 20.dp
}

@Composable
fun AlarmSettingItem(
    title: String,
    description: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = SpacingTokens.s16),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
            ) {
                Text(
                    text = title,
                    color = PickeTheme.colors.colorTextBasic,
                    style = PickeTheme.typography.bodyXsMedium
                )
                Text(
                    text = description,
                    color = PickeTheme.colors.colorTextMuted,
                    style = PickeTheme.typography.captionMdRegular
                )
            }

            AlarmToggle(
                isChecked = isChecked,
                onCheckedChange = onCheckedChange
            )
        }

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeige
        )
    }
}

@Composable
private fun AlarmToggle(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val checkedTrackColor = PickeTheme.colors.colorElementPrimary
    val uncheckedTrackColor = PickeTheme.colors.colorElementGray
    val thumbColor = PickeTheme.colors.colorElementWhite

    val shape = RoundedCornerShape(RadiusTokens.max)
    val thumbPaddings = SpacingTokens.s2 * 2
    val thumbTravel =
        AlarmSettingItemDimens.toggleWidth - AlarmSettingItemDimens.thumbSize - thumbPaddings
    val targetTrackColor = if (isChecked) checkedTrackColor else uncheckedTrackColor
    val targetThumbOffset = if (isChecked) thumbTravel else 0.dp
    val trackColor by animateColorAsState(targetValue = targetTrackColor)
    val thumbOffset by animateDpAsState(targetValue = targetThumbOffset)

    Box(
        modifier = modifier
            .size(
                width = AlarmSettingItemDimens.toggleWidth,
                height = AlarmSettingItemDimens.toggleHeight
            )
            .clip(shape)
            .background(trackColor)
            .toggleable(
                value = isChecked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(SpacingTokens.s2),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(AlarmSettingItemDimens.thumbSize)
                .clip(shape)
                .background(thumbColor)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmSettingItemCheckedPreview() {
    PickeTheme {
        AlarmSettingItem(
            title = stringResource(Res.string.setting_alarm_new_battle_title),
            description = stringResource(Res.string.setting_alarm_new_battle_desc),
            isChecked = true,
            onCheckedChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmSettingItemUncheckedPreview() {
    PickeTheme {
        AlarmSettingItem(
            title = stringResource(Res.string.setting_alarm_new_battle_title),
            description = stringResource(Res.string.setting_alarm_new_battle_desc),
            isChecked = false,
            onCheckedChange = {}
        )
    }
}