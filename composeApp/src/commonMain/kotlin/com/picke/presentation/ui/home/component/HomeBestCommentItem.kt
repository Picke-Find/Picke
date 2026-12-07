package com.picke.presentation.ui.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.home.model.HomeBestCommentUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_reply_corner
import org.jetbrains.compose.resources.painterResource

private const val CONTENT_MAX_LINES = 2
private const val OPTION_BADGE_ID = "optionBadge"

private object HomeBestCommentItemDimens {
    val contentLineHeight = 20.2.sp
}

@Composable
fun HomeBestCommentItem(
    item: HomeBestCommentUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val badgeTextStyle = PickeTheme.typography.bodyXxsMedium

    val textMeasurer = rememberTextMeasurer()
    val badgeTextSize = remember(textMeasurer, item.optionTitle, badgeTextStyle) {
        textMeasurer.measure(text = item.optionTitle, style = badgeTextStyle).size
    }

    val badgeTextWidth = with(density) { badgeTextSize.width.toDp() }
    val badgeTextHeight = with(density) { badgeTextSize.height.toDp() }
    val placeholderWidth = badgeTextWidth + SpacingTokens.s4 + SpacingTokens.s4 + SpacingTokens.s4
    val placeholderHeight = badgeTextHeight + SpacingTokens.s2 + SpacingTokens.s2
    val badgePlaceholder = with(density) {
        Placeholder(
            width = placeholderWidth.toSp(),
            height = placeholderHeight.toSp(),
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    }
    val contentText = buildAnnotatedString {
        appendInlineContent(id = OPTION_BADGE_ID)
        append(item.content)
    }
    val inlineContent = mapOf(
        OPTION_BADGE_ID to InlineTextContent(placeholder = badgePlaceholder) {
            Box(contentAlignment = Alignment.CenterStart) {
                PickeBadge(
                    text = item.optionTitle,
                    horizontalPadding = SpacingTokens.s4,
                    textStyle = badgeTextStyle
                )
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        Text(
            text = item.battleTitle,
            color = PickeTheme.colors.textMuted,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = PickeTheme.typography.bodyXsSemiBold
        )

        Row {
            Icon(
                painter = painterResource(Res.drawable.ic_reply_corner),
                contentDescription = null,
                modifier = Modifier.size(ComponentNumberTokens.iconSm),
                tint = PickeTheme.colors.primary500
            )
            Text(
                text = contentText,
                modifier = Modifier.padding(horizontal = SpacingTokens.s2),
                color = PickeTheme.colors.textSubtler,
                lineHeight = HomeBestCommentItemDimens.contentLineHeight,
                overflow = TextOverflow.Ellipsis,
                maxLines = CONTENT_MAX_LINES,
                inlineContent = inlineContent,
                style = PickeTheme.typography.bodyXsRegular
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeBestCommentItemPreview() {
    PickeTheme {
        Column {
            DummyData.dummyBestComments.forEach { item ->
                HomeBestCommentItem(
                    item = item,
                    onClick = {}
                )
            }
        }
    }
}