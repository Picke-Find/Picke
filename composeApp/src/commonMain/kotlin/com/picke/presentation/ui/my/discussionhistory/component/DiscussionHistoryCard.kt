package com.picke.presentation.ui.my.discussionhistory.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.discussion_history_tag
import org.jetbrains.compose.resources.stringResource

private const val SUMMARY_MAX_LINES = 3

@Composable
fun DiscussionHistoryCard(
    item: DiscussionHistoryUiModel,
    onClick: () -> Unit,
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
            .clickable(onClick = onClick)
            .padding(SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.category != null) {
                PickeBadge(text = stringResource(Res.string.discussion_history_tag, item.category))
            }
            Text(
                text = item.title,
                modifier = Modifier.weight(1f),
                color = PickeTheme.colors.cardBaseTextTitle,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.bodySmMedium
            )
        }

        if (item.summary != null) {
            Text(
                text = item.summary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = SpacingTokens.s6),
                color = PickeTheme.colors.cardBaseTextBody,
                overflow = TextOverflow.Ellipsis,
                maxLines = SUMMARY_MAX_LINES,
                style = PickeTheme.typography.bodyXsRegular
            )
        }

        Text(
            text = item.dateText,
            color = PickeTheme.colors.cardBaseTextDecription,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DiscussionHistoryCardPreview() {
    PickeTheme {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)) {
            DummyData.dummyDiscussionHistories.forEach { item ->
                DiscussionHistoryCard(
                    item = item,
                    onClick = {}
                )
            }
        }
    }
}