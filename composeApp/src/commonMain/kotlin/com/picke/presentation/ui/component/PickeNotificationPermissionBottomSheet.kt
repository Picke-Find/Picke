package com.picke.presentation.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.app_name
import com.picke.resources.logo_picke
import com.picke.resources.notification_permission_sheet_agree
import com.picke.resources.notification_permission_sheet_description
import com.picke.resources.notification_permission_sheet_guide
import com.picke.resources.notification_permission_sheet_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object PickeNotificationPermissionBottomSheetDimens {
    val sheetCornerRadius = 26.dp
    val logoCircleSize = 56.dp
    val logoWidth = 47.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickeNotificationPermissionBottomSheet(
    onAgree: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = PickeNotificationPermissionBottomSheetDimens.sheetCornerRadius,
            topEnd = PickeNotificationPermissionBottomSheetDimens.sheetCornerRadius
        ),
        containerColor = PickeTheme.colors.colorSurfaceWhite,
        dragHandle = {
            PickeBottomSheetDragHandle(
                modifier = Modifier.padding(top = SpacingTokens.s16),
                color = PickeTheme.colors.gray50
            )
        }
    ) {
        NotificationPermissionSheetBody(onAgree = onAgree)
    }
}

@Composable
private fun NotificationPermissionSheetBody(
    onAgree: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16)
            .padding(top = SpacingTokens.s20)
            .navigationBarsPadding()
            .padding(bottom = SpacingTokens.s40),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(PickeNotificationPermissionBottomSheetDimens.logoCircleSize)
                .background(color = PickeTheme.colors.colorSurfacePrimaryLight, shape = CircleShape)
                .border(
                    width = ComponentNumberTokens.borderWidthRegular,
                    color = PickeTheme.colors.colorBorderPrimaryLight,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.logo_picke),
                contentDescription = stringResource(Res.string.app_name),
                modifier = Modifier.width(PickeNotificationPermissionBottomSheetDimens.logoWidth),
                colorFilter = ColorFilter.tint(PickeTheme.colors.primary600)
            )
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        Text(
            text = stringResource(Res.string.notification_permission_sheet_title),
            color = PickeTheme.colors.colorTextBasic,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.headingXl
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s6))
        Text(
            text = stringResource(Res.string.notification_permission_sheet_description),
            color = PickeTheme.colors.colorTextBody,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmRegular
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        Text(
            text = stringResource(Res.string.notification_permission_sheet_guide),
            color = PickeTheme.colors.colorTextMuted,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodyXxsRegular
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        PickeButton(
            text = stringResource(Res.string.notification_permission_sheet_agree),
            onClick = onAgree,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationPermissionSheetBodyPreview() {
    PickeTheme {
        NotificationPermissionSheetBody(onAgree = {})
    }
}