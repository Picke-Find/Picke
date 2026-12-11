package com.picke.presentation.ui.perspective.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeCommentCard
import com.picke.presentation.ui.component.PickeIconCount
import com.picke.presentation.ui.component.PickeMoreMenu
import com.picke.presentation.ui.component.PickeMoreMenuItem
import com.picke.presentation.ui.perspective.model.PerspectiveStatus
import com.picke.presentation.ui.perspective.model.PerspectiveUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.relativeTimeText
import com.picke.resources.Res
import com.picke.resources.comment_like
import com.picke.resources.comment_me
import com.picke.resources.comment_menu_delete
import com.picke.resources.comment_menu_edit
import com.picke.resources.comment_menu_report
import com.picke.resources.comment_reply
import com.picke.resources.comment_status_pending
import com.picke.resources.comment_status_rejected
import com.picke.resources.ic_bell
import com.picke.resources.ic_edit
import com.picke.resources.ic_heart_plus
import com.picke.resources.ic_message
import com.picke.resources.ic_trash
import org.jetbrains.compose.resources.stringResource

@Composable
fun PerspectiveItemCard(
    item: PerspectiveUiModel,
    modifier: Modifier = Modifier,
    contentColor: Color = PickeTheme.colors.textMuted,
    isContentExpanded: Boolean = false,
    isReadOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLikeClick: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onReportClick: (() -> Unit)? = null
) {
    val isReviewing = item.status != PerspectiveStatus.PUBLISHED
    val menuItems = perspectiveMenuItems(
        item = item,
        isReadOnly = isReadOnly,
        onEditClick = onEditClick,
        onDeleteClick = onDeleteClick,
        onReportClick = onReportClick
    )
    val actions: (@Composable RowScope.() -> Unit)? =
        if (isReviewing && menuItems.isEmpty()) {
            null
        } else {
            {
                if (!isReviewing) {
                    PerspectiveItemCounts(
                        item = item,
                        onLikeClick = if (isReadOnly) null else onLikeClick
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (menuItems.isNotEmpty()) {
                    PickeMoreMenu(items = menuItems)
                }
            }
        }

    PickeCommentCard(
        profileImageUrl = item.profileImageUrl,
        nickname = if (item.isMine) stringResource(Res.string.comment_me) else item.nickname,
        timeAgo = relativeTimeText(item.createdAt),
        content = item.content,
        modifier = modifier,
        backgroundColor = item.status.backgroundColor(),
        contentColor = contentColor,
        isContentExpanded = isContentExpanded,
        onClick = onClick,
        badge = {
            if (isReviewing) {
                PerspectiveStatusBadge(status = item.status)
            } else {
                PickeBadge(text = item.optionTitle, horizontalPadding = SpacingTokens.s4)
            }
        },
        actions = actions
    )
}

private fun perspectiveMenuItems(
    item: PerspectiveUiModel,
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
    if (isReadOnly || item.status == PerspectiveStatus.PENDING) return emptyList()

    val deleteItem = if (onDeleteClick != null && item.status == PerspectiveStatus.PUBLISHED) {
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

@Composable
private fun PerspectiveItemCounts(
    item: PerspectiveUiModel,
    onLikeClick: (() -> Unit)?
) {
    val likeColor = if (item.isLiked) PickeTheme.colors.primary500 else PickeTheme.colors.textMuted

    PickeIconCount(
        icon = Res.drawable.ic_heart_plus,
        contentDescription = stringResource(Res.string.comment_like),
        count = item.likeCount,
        contentColor = likeColor,
        onClick = onLikeClick
    )
    PickeIconCount(
        icon = Res.drawable.ic_message,
        contentDescription = stringResource(Res.string.comment_reply),
        count = item.commentCount
    )
}

@Composable
private fun PerspectiveStatusBadge(
    status: PerspectiveStatus,
    modifier: Modifier = Modifier
) {
    // TODO: 토큰 동기화 - 거절 상태 배지 (Figma 디자인 없음, Android는 #A64D47)
    val badgeColor =
        if (status == PerspectiveStatus.REJECTED) PickeTheme.colors.colorDanger600 else PickeTheme.colors.secondary500

    val textRes =
        if (status == PerspectiveStatus.REJECTED) Res.string.comment_status_rejected else Res.string.comment_status_pending

    Text(
        text = stringResource(textRes),
        modifier = modifier
            .background(color = badgeColor, shape = RoundedCornerShape(RadiusTokens.default))
            .padding(
                horizontal = ComponentNumberTokens.paddingBadgeHorizontal,
                vertical = ComponentNumberTokens.paddingBadgeVertical
            ),
        color = PickeTheme.colors.textInverse,
        style = PickeTheme.typography.bodyXxsMedium
    )
}

// TODO: 토큰 동기화 - 거절 상태 배경 (Figma 디자인 없음, Android는 #FFF9F9)
@Composable
private fun PerspectiveStatus.backgroundColor(): Color = when (this) {
    PerspectiveStatus.PUBLISHED -> PickeTheme.colors.colorSurfaceWhite

    PerspectiveStatus.PENDING -> PickeTheme.colors.secondary50

    PerspectiveStatus.REJECTED -> PickeTheme.colors.colorDanger50
}

@Preview(showBackground = true)
@Composable
private fun PerspectiveItemCardPreview() {
    PickeTheme {
        Column {
            PerspectiveItemCard(item = DummyData.dummyPerspectives.first())
            PerspectiveItemCard(
                item = DummyData.dummyPerspectives.last().copy(status = PerspectiveStatus.PENDING)
            )
            PerspectiveItemCard(
                item = DummyData.dummyPerspectives.last().copy(status = PerspectiveStatus.REJECTED)
            )
        }
    }
}