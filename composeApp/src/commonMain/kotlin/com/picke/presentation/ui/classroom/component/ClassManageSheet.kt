package com.picke.presentation.ui.classroom.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_manage_delete
import com.picke.resources.class_manage_delete_description
import com.picke.resources.class_manage_edit
import com.picke.resources.class_manage_edit_description
import com.picke.resources.class_manage_leave
import com.picke.resources.class_manage_leave_description
import com.picke.resources.class_manage_share
import com.picke.resources.class_manage_share_description
import com.picke.resources.class_manage_title
import com.picke.resources.ic_arrow_right_a
import com.picke.resources.ic_arrow_up_right
import com.picke.resources.ic_edit
import com.picke.resources.ic_log_out
import com.picke.resources.ic_trash
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object ClassManageSheetDimens {
    val iconContainerSize = 40.dp
}

@Composable
fun ClassManageSheet(
    isOwner: Boolean,
    onEditClick: () -> Unit,
    onShareCodeClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClassBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        ClassManageSheetContent(
            isOwner = isOwner,
            onEditClick = onEditClick,
            onShareCodeClick = onShareCodeClick,
            onDeleteClick = onDeleteClick,
            onLeaveClick = onLeaveClick
        )
    }
}

@Composable
private fun ClassManageSheetContent(
    isOwner: Boolean,
    onEditClick: () -> Unit,
    onShareCodeClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onLeaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(bottom = SpacingTokens.s24)) {
        Text(
            text = stringResource(Res.string.class_manage_title),
            modifier = Modifier.padding(
                start = SpacingTokens.s16,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s20
            ),
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.headingXl
        )

        if (isOwner) {
            ClassManageItem(
                icon = Res.drawable.ic_edit,
                title = stringResource(Res.string.class_manage_edit),
                description = stringResource(Res.string.class_manage_edit_description),
                onClick = onEditClick
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = SpacingTokens.s16),
                thickness = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorDividerBeige
            )
        }

        ClassManageItem(
            icon = Res.drawable.ic_arrow_up_right,
            title = stringResource(Res.string.class_manage_share),
            description = stringResource(Res.string.class_manage_share_description),
            onClick = onShareCodeClick
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = SpacingTokens.s16),
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorDividerBeige
        )

        if (isOwner) {
            ClassManageItem(
                icon = Res.drawable.ic_trash,
                title = stringResource(Res.string.class_manage_delete),
                description = stringResource(Res.string.class_manage_delete_description),
                onClick = onDeleteClick,
                iconSize = ComponentNumberTokens.iconMd
            )
        } else {
            ClassManageItem(
                icon = Res.drawable.ic_log_out,
                title = stringResource(Res.string.class_manage_leave),
                description = stringResource(Res.string.class_manage_leave_description),
                onClick = onLeaveClick
            )
        }
    }
}

@Composable
private fun ClassManageItem(
    icon: DrawableResource,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = ComponentNumberTokens.iconLg
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(ClassManageSheetDimens.iconContainerSize)
                .background(
                    color = PickeTheme.colors.colorElementPrimaryLighter,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = PickeTheme.colors.iconPrimaryDefault
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s2)
        ) {
            Text(
                text = title,
                color = PickeTheme.colors.colorTextBasic,
                style = PickeTheme.typography.bodyMdSemiBold
            )
            Text(
                text = description,
                color = PickeTheme.colors.colorTextMuted,
                style = PickeTheme.typography.bodyXsRegular
            )
        }

        Icon(
            painter = painterResource(Res.drawable.ic_arrow_right_a),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = PickeTheme.colors.iconGrayDefault
        )
    }
}

@Preview(name = "운영자", showBackground = true)
@Composable
private fun ClassManageSheetOwnerPreview() {
    PickeTheme {
        ClassManageSheetContent(
            isOwner = true,
            onEditClick = {},
            onShareCodeClick = {},
            onDeleteClick = {},
            onLeaveClick = {},
            modifier = Modifier
                .background(PickeTheme.colors.colorBackgroundWhite)
                .padding(top = SpacingTokens.s20)
        )
    }
}

@Preview(name = "참여자", showBackground = true)
@Composable
private fun ClassManageSheetMemberPreview() {
    PickeTheme {
        ClassManageSheetContent(
            isOwner = false,
            onEditClick = {},
            onShareCodeClick = {},
            onDeleteClick = {},
            onLeaveClick = {},
            modifier = Modifier
                .background(PickeTheme.colors.colorBackgroundWhite)
                .padding(top = SpacingTokens.s20)
        )
    }
}