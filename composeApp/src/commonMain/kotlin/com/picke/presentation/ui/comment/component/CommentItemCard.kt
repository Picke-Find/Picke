package com.picke.presentation.ui.comment.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.comment.model.CommentUiModel
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeCommentCard
import com.picke.presentation.ui.component.PickeIconCount
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.relativeTimeText
import com.picke.resources.Res
import com.picke.resources.comment_like
import com.picke.resources.comment_me
import com.picke.resources.ic_heart_plus
import org.jetbrains.compose.resources.stringResource

@Composable
fun CommentItemCard(
    item: CommentUiModel,
    modifier: Modifier = Modifier
) {
    val likeColor = if (item.isLiked) PickeTheme.colors.primary500 else PickeTheme.colors.textMuted

    val stance = item.stance

    PickeCommentCard(
        profileImageUrl = item.profileImageUrl,
        nickname = if (item.isMine) stringResource(Res.string.comment_me) else item.nickname,
        timeAgo = relativeTimeText(item.createdAt),
        content = item.content,
        modifier = modifier,
        contentColor = PickeTheme.colors.textBody,
        isContentExpanded = true,
        badge = {
            if (stance != null) {
                PickeBadge(text = stance, horizontalPadding = SpacingTokens.s4)
            }
        },
        actions = {
            PickeIconCount(
                icon = Res.drawable.ic_heart_plus,
                contentDescription = stringResource(Res.string.comment_like),
                count = item.likeCount,
                contentColor = likeColor
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun CommentItemCardPreview() {
    PickeTheme {
        Column {
            CommentItemCard(item = DummyData.dummyComments.first())
            CommentItemCard(item = DummyData.dummyComments.last())
        }
    }
}