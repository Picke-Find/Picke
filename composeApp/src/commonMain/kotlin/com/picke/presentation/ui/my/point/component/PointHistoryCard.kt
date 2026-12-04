package com.picke.presentation.ui.my.point.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.my.point.model.PointCreditType
import com.picke.presentation.ui.my.point.model.PointHistoryUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.point_amount_earned
import com.picke.resources.point_amount_used
import com.picke.resources.point_earned
import com.picke.resources.point_type_attendance_streak
import com.picke.resources.point_type_battle_entry
import com.picke.resources.point_type_best_comment
import com.picke.resources.point_type_default_credit
import com.picke.resources.point_type_free_charge
import com.picke.resources.point_type_majority_win
import com.picke.resources.point_type_today_credit
import com.picke.resources.point_type_topic_adopted
import com.picke.resources.point_type_topic_suggest
import com.picke.resources.point_type_unknown
import com.picke.resources.point_used
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PointHistoryCard(
    item: PointHistoryUiModel,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)
    val amountText = if (item.isEarned) {
        stringResource(Res.string.point_amount_earned, item.amount)
    } else {
        stringResource(Res.string.point_amount_used, item.amount)
    }
    val amountColor = if (item.isEarned) {
        PickeTheme.colors.colorTextPrimary
    } else {
        PickeTheme.colors.colorTextBasic
    }
    val changeText =
        stringResource(if (item.isEarned) Res.string.point_earned else Res.string.point_used)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(SpacingTokens.s16),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
        ) {
            Text(
                text = stringResource(item.creditType.titleRes()),
                color = PickeTheme.colors.colorTextBasic,
                style = PickeTheme.typography.bodySmSemiBold
            )
            Text(
                text = item.dateText,
                color = PickeTheme.colors.colorTextMuted,
                style = PickeTheme.typography.bodyXxsMedium
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = amountText,
                color = amountColor,
                style = PickeTheme.typography.bodySmSemiBold
            )
            Text(
                text = changeText,
                color = PickeTheme.colors.colorTextMuted,
                style = PickeTheme.typography.bodyXxsMedium
            )
        }
    }
}

private fun PointCreditType.titleRes(): StringResource = when (this) {
    PointCreditType.TODAY_CREDIT -> Res.string.point_type_today_credit

    PointCreditType.ATTENDANCE_STREAK -> Res.string.point_type_attendance_streak

    PointCreditType.DEFAULT_CREDIT -> Res.string.point_type_default_credit

    PointCreditType.BATTLE_ENTRY -> Res.string.point_type_battle_entry

    PointCreditType.MAJORITY_WIN -> Res.string.point_type_majority_win

    PointCreditType.BEST_COMMENT -> Res.string.point_type_best_comment

    PointCreditType.FREE_CHARGE -> Res.string.point_type_free_charge

    PointCreditType.TOPIC_SUGGEST -> Res.string.point_type_topic_suggest

    PointCreditType.TOPIC_ADOPTED -> Res.string.point_type_topic_adopted

    PointCreditType.UNKNOWN -> Res.string.point_type_unknown
}

@Preview(showBackground = true)
@Composable
private fun PointHistoryCardPreview() {
    PickeTheme {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            DummyData.dummyPointHistories.forEach { item ->
                PointHistoryCard(item = item)
            }
        }
    }
}