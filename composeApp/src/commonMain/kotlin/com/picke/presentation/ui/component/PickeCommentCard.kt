package com.picke.presentation.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.comment_like
import com.picke.resources.comment_menu_report
import com.picke.resources.comment_read_more
import com.picke.resources.comment_reply
import com.picke.resources.ic_bell
import com.picke.resources.ic_heart_plus
import com.picke.resources.ic_message
import org.jetbrains.compose.resources.stringResource

private const val CONTENT_MAX_LINES = 3

enum class PickeCommentCardStyle {
    DIVIDER,
    OUTLINED
}

internal class PickeCommentCardAppearance(
    val shape: Shape,
    val border: BorderStroke?,
    val contentPadding: PaddingValues,
    val actionsSpacing: Dp,
    val hasDivider: Boolean
)

@Composable
fun PickeCommentCard(
    profileImageUrl: String?,
    nickname: String,
    timeAgo: String,
    content: String,
    modifier: Modifier = Modifier,
    style: PickeCommentCardStyle = PickeCommentCardStyle.DIVIDER,
    backgroundColor: Color = PickeTheme.colors.colorSurfaceWhite,
    contentColor: Color = PickeTheme.colors.textMuted,
    isContentExpanded: Boolean = false,
    onClick: (() -> Unit)? = null,
    onReadMoreClick: (() -> Unit)? = null,
    badge: @Composable () -> Unit = {},
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val appearance = style.appearance()

    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    val borderModifier = if (appearance.border != null) {
        Modifier.border(appearance.border, appearance.shape)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(appearance.shape)
            .background(backgroundColor)
            .then(borderModifier)
            .then(clickModifier)
    ) {
        Column(
            modifier = Modifier.padding(appearance.contentPadding),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileImage(
                    imageUrl = profileImageUrl,
                    size = ComponentNumberTokens.avatarSm,
                    backgroundColor = PickeTheme.colors.colorSurfaceBeigeDarker
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = nickname,
                        color = PickeTheme.colors.colorTextBasic,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = PickeTheme.typography.bodyXxsSemiBold
                    )
                    Text(
                        text = timeAgo,
                        color = PickeTheme.colors.textMuted,
                        maxLines = 1,
                        style = PickeTheme.typography.captionSmSemiBold
                    )
                }

                badge()
            }

            Column(verticalArrangement = Arrangement.spacedBy(appearance.actionsSpacing)) {
                Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                    Text(
                        text = content,
                        modifier = Modifier.padding(horizontal = SpacingTokens.s2),
                        color = contentColor,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = if (isContentExpanded) Int.MAX_VALUE else CONTENT_MAX_LINES,
                        style = PickeTheme.typography.bodyXsRegular
                    )

                    if (onReadMoreClick != null) {
                        Text(
                            text = stringResource(Res.string.comment_read_more),
                            modifier = Modifier
                                .padding(horizontal = SpacingTokens.s2)
                                .clickable(
                                    interactionSource = null,
                                    indication = null,
                                    onClick = onReadMoreClick
                                ),
                            color = PickeTheme.colors.colorTextFaint,
                            style = PickeTheme.typography.captionLgMedium
                        )
                    }
                }

                if (actions != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions
                    )
                }
            }
        }

        if (appearance.hasDivider) {
            HorizontalDivider(
                thickness = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorDividerBeige
            )
        }
    }
}

@Composable
internal fun PickeCommentCardStyle.appearance(): PickeCommentCardAppearance = when (this) {
    PickeCommentCardStyle.DIVIDER -> {
        PickeCommentCardAppearance(
            shape = RectangleShape,
            border = null,
            contentPadding = PaddingValues(
                horizontal = SpacingTokens.s16,
                vertical = SpacingTokens.s12
            ),
            actionsSpacing = SpacingTokens.s8,
            hasDivider = true
        )
    }

    PickeCommentCardStyle.OUTLINED -> {
        PickeCommentCardAppearance(
            shape = RoundedCornerShape(RadiusTokens.default),
            border = BorderStroke(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige
            ),
            contentPadding = PaddingValues(SpacingTokens.s12),
            actionsSpacing = SpacingTokens.s12,
            hasDivider = false
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeCommentCardPreview() {
    PickeTheme {
        Column {
            PickeCommentCard(
                profileImageUrl = null,
                nickname = "사유하는 라쿤",
                timeAgo = "2분 전",
                content = "제도화가 무서운 건, 사회적 압력이 '선택'을 '의무'로 바꿀 수 있다는 거예요. 네덜란드 사례를 보면 우려가 현실이 되고 있죠. 제도화가 진행될수록 개인의 판단보다 사회의 기준이 앞서게 됩니다.",
                onClick = {},
                onReadMoreClick = {},
                badge = { PickeBadge(text = "변기는 변기다", horizontalPadding = SpacingTokens.s4) }
            ) {
                PickeIconCount(
                    icon = Res.drawable.ic_heart_plus,
                    contentDescription = stringResource(Res.string.comment_like),
                    count = 1340
                )
                PickeIconCount(
                    icon = Res.drawable.ic_message,
                    contentDescription = stringResource(Res.string.comment_reply),
                    count = 23
                )

                Spacer(modifier = Modifier.weight(1f))

                PickeMoreMenu(
                    items = listOf(
                        PickeMoreMenuItem(
                            icon = Res.drawable.ic_bell,
                            text = Res.string.comment_menu_report,
                            onClick = {}
                        )
                    )
                )
            }
            PickeCommentCard(
                profileImageUrl = null,
                nickname = "사색하는 사슴",
                timeAgo = "5분 전",
                content = "네덜란드 사례를 일반화하기엔 무리가 있지 않나요?",
                badge = { PickeBadge(text = "예술이다", horizontalPadding = SpacingTokens.s4) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeCommentCardOutlinedPreview() {
    PickeTheme {
        Column(
            modifier = Modifier
                .background(PickeTheme.colors.backgroundBeige)
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
        ) {
            PickeCommentCard(
                profileImageUrl = null,
                nickname = "사유하는 라쿤",
                timeAgo = "2분 전",
                content = "제도화가 무서운 건, 사회적 압력이 '선택'을 '의무'로 바꿀 수 있다는 거예요.",
                style = PickeCommentCardStyle.OUTLINED,
                onClick = {},
                badge = { PickeBadge(text = "변기는 변기다", horizontalPadding = SpacingTokens.s4) }
            ) {
                Spacer(modifier = Modifier.weight(1f))

                PickeIconCount(
                    icon = Res.drawable.ic_heart_plus,
                    contentDescription = stringResource(Res.string.comment_like),
                    count = 1340
                )
            }
            PickeCommentCard(
                profileImageUrl = null,
                nickname = "사색하는 사슴",
                timeAgo = "5분 전",
                content = "네덜란드 사례를 일반화하기엔 무리가 있지 않나요?",
                style = PickeCommentCardStyle.OUTLINED,
                onClick = {}
            ) {
                Spacer(modifier = Modifier.weight(1f))

                PickeIconCount(
                    icon = Res.drawable.ic_heart_plus,
                    contentDescription = stringResource(Res.string.comment_like),
                    count = 0
                )
            }
        }
    }
}