package com.picke.presentation.ui.my.philosophertype.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.my.philosophertype.model.FavoriteTopicUiModel
import com.picke.presentation.ui.my.philosophertype.model.PreferenceReportUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.formatRank
import com.picke.resources.Res
import com.picke.resources.philosopher_type_report_battle_win_rate
import com.picke.resources.philosopher_type_report_opinion_changes
import com.picke.resources.philosopher_type_report_topic_count
import com.picke.resources.philosopher_type_report_topic_tag
import com.picke.resources.philosopher_type_report_total_participation
import com.picke.resources.philosopher_type_report_win_rate_value
import org.jetbrains.compose.resources.stringResource

@Composable
fun PhilosopherTypePreferenceReportCard(
    preferenceReport: PreferenceReportUiModel,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.colorSurfaceWhite)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(top = SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = SpacingTokens.s16)
        ) {
            ReportStatItem(
                value = preferenceReport.totalParticipation.toString(),
                label = stringResource(Res.string.philosopher_type_report_total_participation),
                modifier = Modifier.weight(1f)
            )

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                color = PickeTheme.colors.colorDividerBeige
            )

            ReportStatItem(
                value = preferenceReport.opinionChanges.toString(),
                label = stringResource(Res.string.philosopher_type_report_opinion_changes),
                modifier = Modifier.weight(1f)
            )

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                color = PickeTheme.colors.colorDividerBeige
            )

            ReportStatItem(
                value = stringResource(
                    Res.string.philosopher_type_report_win_rate_value,
                    preferenceReport.battleWinRate
                ),
                label = stringResource(Res.string.philosopher_type_report_battle_win_rate),
                modifier = Modifier.weight(1f)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            preferenceReport.favoriteTopics.forEach { topic ->
                HorizontalDivider(color = PickeTheme.colors.colorBorderBeige)

                FavoriteTopicRow(topic = topic)
            }
        }
    }
}

@Composable
private fun ReportStatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = PickeTheme.colors.colorTextBasic,
            style = PickeTheme.typography.bodyLgBold
        )
        Text(
            text = label,
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.captionSmMedium
        )
    }
}

@Composable
private fun FavoriteTopicRow(
    topic: FavoriteTopicUiModel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatRank(topic.rank),
            color = PickeTheme.colors.textSecondary,
            style = PickeTheme.typography.captionSmBold
        )
        Text(
            text = stringResource(Res.string.philosopher_type_report_topic_tag, topic.tagName),
            modifier = Modifier.weight(1f),
            color = PickeTheme.colors.colorTextBasic,
            style = PickeTheme.typography.captionLgMedium
        )
        Text(
            text = stringResource(
                Res.string.philosopher_type_report_topic_count,
                topic.participationCount
            ),
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.captionSmMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypePreferenceReportCardPreview() {
    PickeTheme {
        PhilosopherTypePreferenceReportCard(
            preferenceReport = DummyData.dummyPhilosopherType.preferenceReport,
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}