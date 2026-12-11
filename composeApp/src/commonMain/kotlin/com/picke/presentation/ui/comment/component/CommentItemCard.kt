package com.picke.presentation.ui.comment.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.comment.model.CommentUiModel
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeCommentCard
import com.picke.presentation.ui.component.PickeIconCount
import com.picke.presentation.ui.component.PickeMoreMenu
import com.picke.presentation.ui.component.PickeMoreMenuItem
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.relativeTimeText
import com.picke.resources.Res
import com.picke.resources.comment_like
import com.picke.resources.comment_me
import com.picke.resources.comment_menu_delete
import com.picke.resources.comment_menu_edit
import com.picke.resources.comment_menu_report
import com.picke.resources.ic_bell
import com.picke.resources.ic_edit
import com.picke.resources.ic_heart_plus
import com.picke.resources.ic_trash
import org.jetbrains.compose.resources.stringResource

@Composable
fun CommentItemCard(
    item: CommentUiModel,
    modifier: Modifier = Modifier,
    isReadOnly: Boolean = false,
    onLikeClick: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onReportClick: (() -> Unit)? = null
) {
    val likeColor = if (item.isLiked) PickeTheme.colors.primary500 else PickeTheme.colors.textMuted

    val stance = item.stance
    val menuItems = commentMenuItems(
        item = item,
        isReadOnly = isReadOnly,
        onEditClick = onEditClick,
        onDeleteClick = onDeleteClick,
        onReportClick = onReportClick
    )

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
                contentColor = likeColor,
                onClick = if (isReadOnly) null else onLikeClick
            )

            Spacer(modifier = Modifier.weight(1f))

            if (menuItems.isNotEmpty()) {
                PickeMoreMenu(items = menuItems)
            }
        }
    )
}

private fun commentMenuItems(
    item: CommentUiModel,
    isReadOnly: Boolean,
    onEditClick: (() -> Unit)?,
    onDeleteClick: (() -> Unit)?,
    onReportClick: (() -> Unit)?
): List<PickeMoreMenuItem> {
    if (!item.isMine) {
        val reportItem = if (onReportClick != null) {
            PickeMoreMenuItem(
                icon = Res.drawable.ic_bell,
                text = Res.string.comment_menu_report,
                onClick = onReportClick
            )
        } else {
            null
        }
        return listOfNotNull(reportItem)
    }
    if (isReadOnly) return emptyList()

    val deleteItem = if (onDeleteClick != null) {
        PickeMoreMenuItem(
            icon = Res.drawable.ic_trash,
            text = Res.string.comment_menu_delete,
            onClick = onDeleteClick
        )
    } else {
        null
    }
    val editItem = if (onEditClick != null) {
        PickeMoreMenuItem(
            icon = Res.drawable.ic_edit,
            text = Res.string.comment_menu_edit,
            onClick = onEditClick
        )
    } else {
        null
    }
    return listOfNotNull(deleteItem, editItem)
}

@Preview(showBackground = true)
@Composable
private fun CommentItemCardPreview() {
    PickeTheme {
        Column {
            CommentItemCard(
                item = DummyData.dummyComments.first(),
                onReportClick = {}
            )
            CommentItemCard(
                item = DummyData.dummyComments.last(),
                onEditClick = {},
                onDeleteClick = {}
            )
        }
    }
}