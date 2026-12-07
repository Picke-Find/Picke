package com.picke.presentation.ui.alarm.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.alarm.model.AlarmCategory
import com.picke.presentation.ui.alarm.model.AlarmDetailCode
import com.picke.presentation.ui.alarm.model.AlarmUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.relativeTimeText
import com.picke.resources.Res
import com.picke.resources.ic_alarm_battle
import com.picke.resources.ic_alarm_calendar
import com.picke.resources.ic_alarm_comment
import com.picke.resources.ic_alarm_like
import com.picke.resources.ic_alarm_notice
import com.picke.resources.ic_alarm_point
import com.picke.resources.ic_alarm_vote
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private object AlarmCardDimens {
    val unreadDotSize = 4.dp
    val unreadDotInset = 7.dp
}

private const val BODY_MAX_LINES = 2

@Composable
fun AlarmCard(
    item: AlarmUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.colorSurfaceWhite)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(item.iconRes()),
                contentDescription = null,
                modifier = Modifier.size(ComponentNumberTokens.iconLg),
                tint = PickeTheme.colors.iconGrayDefault
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
                ) {
                    Text(
                        text = item.title,
                        modifier = Modifier.weight(1f),
                        color = PickeTheme.colors.colorTextMuted,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = PickeTheme.typography.captionLgMedium
                    )
                    Text(
                        text = relativeTimeText(item.createdAt),
                        color = PickeTheme.colors.colorTextMuted,
                        maxLines = 1,
                        style = PickeTheme.typography.captionLgMedium
                    )
                }

                if (item.body != null) {
                    Text(
                        text = item.body,
                        color = PickeTheme.colors.colorTextBasic,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = BODY_MAX_LINES,
                        style = PickeTheme.typography.bodySmSemiBold
                    )
                }
            }
        }

        if (!item.isRead) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        top = AlarmCardDimens.unreadDotInset,
                        end = AlarmCardDimens.unreadDotInset
                    )
                    .size(AlarmCardDimens.unreadDotSize)
                    .background(PickeTheme.colors.colorIconPrimary, CircleShape)
            )
        }
    }
}

private fun AlarmUiModel.iconRes(): DrawableResource = when (category) {
    AlarmCategory.CONTENT -> detailCode.contentIconRes()
    AlarmCategory.NOTICE -> detailCode.noticeIconRes()
    AlarmCategory.EVENT -> Res.drawable.ic_alarm_calendar
    AlarmCategory.ALL -> Res.drawable.ic_alarm_point
}

private fun AlarmDetailCode.contentIconRes(): DrawableResource = when (this) {
    AlarmDetailCode.NEW_BATTLE -> Res.drawable.ic_alarm_battle

    AlarmDetailCode.COMMENT_LIKE -> Res.drawable.ic_alarm_like

    AlarmDetailCode.NEW_COMMENT -> Res.drawable.ic_alarm_comment

    AlarmDetailCode.CREDIT_EARNED -> Res.drawable.ic_alarm_point

    AlarmDetailCode.VOTE_RESULT,
    AlarmDetailCode.POLICY_CHANGE,
    AlarmDetailCode.PROMOTION,
    AlarmDetailCode.DAILY_MESSAGE,
    AlarmDetailCode.UNKNOWN -> Res.drawable.ic_alarm_vote
}

private fun AlarmDetailCode.noticeIconRes(): DrawableResource = when (this) {
    AlarmDetailCode.DAILY_MESSAGE -> Res.drawable.ic_alarm_battle

    AlarmDetailCode.NEW_BATTLE,
    AlarmDetailCode.VOTE_RESULT,
    AlarmDetailCode.CREDIT_EARNED,
    AlarmDetailCode.COMMENT_LIKE,
    AlarmDetailCode.NEW_COMMENT,
    AlarmDetailCode.POLICY_CHANGE,
    AlarmDetailCode.PROMOTION,
    AlarmDetailCode.UNKNOWN -> Res.drawable.ic_alarm_notice
}

@Preview(showBackground = true)
@Composable
private fun AlarmCardPreview() {
    PickeTheme {
        AlarmCard(
            item = DummyData.dummyAlarms.first(),
            onClick = {}
        )
    }
}