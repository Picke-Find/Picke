package com.picke.presentation.ui.my.contenthistory.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeCommentCard
import com.picke.presentation.ui.component.PickeCommentCardStyle
import com.picke.presentation.ui.component.PickeIconCount
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.relativeTimeText
import com.picke.resources.Res
import com.picke.resources.comment_like
import com.picke.resources.ic_heart_plus
import org.jetbrains.compose.resources.stringResource

@Composable
fun ContentHistoryCard(
    item: ContentHistoryUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PickeCommentCard(
        profileImageUrl = item.profileImageUrl,
        nickname = item.nickname,
        timeAgo = relativeTimeText(item.createdAt),
        content = item.content,
        modifier = modifier,
        style = PickeCommentCardStyle.OUTLINED,
        onClick = onClick,
        badge = {
            if (item.optionTitle != null) {
                PickeBadge(text = item.optionTitle, horizontalPadding = SpacingTokens.s4)
            }
        }
    ) {
        Spacer(modifier = Modifier.weight(1f))

        PickeIconCount(
            icon = Res.drawable.ic_heart_plus,
            contentDescription = stringResource(Res.string.comment_like),
            count = item.likeCount
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentHistoryCardPreview() {
    PickeTheme {
        ContentHistoryCard(
            item = DummyData.dummyContentHistories.first(),
            onClick = {}
        )
    }
}