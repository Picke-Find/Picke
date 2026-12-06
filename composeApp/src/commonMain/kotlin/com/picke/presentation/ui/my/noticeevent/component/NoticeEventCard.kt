package com.picke.presentation.ui.my.noticeevent.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.formatDate
import com.picke.resources.Res
import com.picke.resources.notice_event_tab_event
import com.picke.resources.notice_event_tab_notice
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoticeEventCard(
    item: NoticeEventUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.cardBaseBackgroundDefault)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.cardBaseBorderDefault,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        PickeBadge(text = stringResource(item.type.badgeRes()))

        Text(
            text = item.title,
            color = PickeTheme.colors.cardBaseTextTitle,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = PickeTheme.typography.bodySmMedium
        )
        Text(
            text = formatDate(item.createdAt),
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.bodyXxsRegular
        )
    }
}

private fun NoticeEventTab.badgeRes(): StringResource = when (this) {
    NoticeEventTab.NOTICE -> Res.string.notice_event_tab_notice
    NoticeEventTab.EVENT -> Res.string.notice_event_tab_event
}

@Preview(showBackground = true)
@Composable
private fun NoticeEventCardPreview() {
    PickeTheme {
        NoticeEventCard(
            item = DummyData.dummyNoticeEvents.first(),
            onClick = {}
        )
    }
}