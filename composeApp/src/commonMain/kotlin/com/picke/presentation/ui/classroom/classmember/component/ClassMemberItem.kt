package com.picke.presentation.ui.classroom.classmember.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiModel
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_member_me
import com.picke.resources.class_member_operator
import com.picke.resources.class_member_remove
import com.picke.resources.class_name_sheet_edit
import com.picke.resources.ic_minus_circle
import com.picke.resources.ic_pencil
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassMemberItem(
    member: ClassMemberUiModel,
    canRemove: Boolean,
    onEditNameClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeText = when {
        member.isOperator -> stringResource(Res.string.class_member_operator)
        member.isMe -> stringResource(Res.string.class_member_me)
        else -> null
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SpacingTokens.s16),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileImage(
            imageUrl = member.imageUrl,
            size = ComponentNumberTokens.avatarSm
        )

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = member.name,
                modifier = Modifier.weight(1f, fill = false),
                color = PickeTheme.colors.cardBaseTextTitle,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.bodyLgMedium
            )

            if (member.isMe) {
                Icon(
                    painter = painterResource(Res.drawable.ic_pencil),
                    contentDescription = stringResource(Res.string.class_name_sheet_edit),
                    modifier = Modifier
                        .size(ComponentNumberTokens.iconMd)
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            role = Role.Button,
                            onClick = onEditNameClick
                        ),
                    tint = PickeTheme.colors.textDefault
                )
            }
        }

        when {
            badgeText != null -> {
                PickeBadge(
                    text = badgeText,
                    horizontalPadding = SpacingTokens.s4
                )
            }

            canRemove -> {
                Icon(
                    painter = painterResource(Res.drawable.ic_minus_circle),
                    contentDescription = stringResource(Res.string.class_member_remove),
                    modifier = Modifier
                        .size(ComponentNumberTokens.iconLg)
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            role = Role.Button,
                            onClick = onRemoveClick
                        ),
                    tint = Color.Unspecified
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassMemberItemPreview() {
    PickeTheme {
        Column(modifier = Modifier.padding(horizontal = SpacingTokens.s16)) {
            DummyData.dummyClassMembers.forEach { member ->
                ClassMemberItem(
                    member = member,
                    canRemove = !member.isMe,
                    onEditNameClick = {},
                    onRemoveClick = {}
                )
            }
        }
    }
}