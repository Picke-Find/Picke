package com.picke.presentation.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ic_link
import com.picke.resources.ic_x
import com.picke.resources.logo_share_instagram
import com.picke.resources.logo_share_kakao
import com.picke.resources.share_dialog_close
import com.picke.resources.share_dialog_copy_link
import com.picke.resources.share_dialog_instagram
import com.picke.resources.share_dialog_kakao
import com.picke.resources.share_dialog_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object ShareDialogDimens {
    val cornerRadius = 6.dp
    val closeIconPadding = 5.dp
    val itemMinWidth = 52.dp
    val itemIconSize = 42.dp
}

enum class ShareChannel {
    KAKAO,
    INSTAGRAM,
    LINK
}

@Composable
fun ShareDialog(
    channels: List<ShareChannel>,
    onChannelClick: (ShareChannel) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(ShareDialogDimens.cornerRadius)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(PickeTheme.colors.beige600, shape)
                .border(ComponentNumberTokens.borderWidthMedium, PickeTheme.colors.beige900, shape)
                .padding(vertical = SpacingTokens.s8)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingTokens.s20, vertical = SpacingTokens.s8),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.share_dialog_title),
                    color = PickeTheme.colors.gray500,
                    style = PickeTheme.typography.headingSm
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_x),
                    contentDescription = stringResource(Res.string.share_dialog_close),
                    modifier = Modifier
                        .size(ComponentNumberTokens.iconLg)
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            onClick = onDismiss
                        )
                        .padding(ShareDialogDimens.closeIconPadding),
                    tint = PickeTheme.colors.gray500
                )
            }

            HorizontalDivider(
                thickness = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.gray500
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingTokens.s24, vertical = SpacingTokens.s12),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                channels.forEach { channel ->
                    ShareDialogItem(
                        channel = channel,
                        onClick = { onChannelClick(channel) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareDialogItem(
    channel: ShareChannel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = stringResource(channel.titleRes())

    Column(
        modifier = modifier
            .widthIn(min = ShareDialogDimens.itemMinWidth)
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(channel.iconRes()),
            contentDescription = null,
            modifier = Modifier.size(ShareDialogDimens.itemIconSize),
            tint = PickeTheme.colors.primary500
        )
        Text(
            text = title,
            color = PickeTheme.colors.primary500,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

private fun ShareChannel.iconRes(): DrawableResource = when (this) {
    ShareChannel.KAKAO -> Res.drawable.logo_share_kakao
    ShareChannel.INSTAGRAM -> Res.drawable.logo_share_instagram
    ShareChannel.LINK -> Res.drawable.ic_link
}

private fun ShareChannel.titleRes(): StringResource = when (this) {
    ShareChannel.KAKAO -> Res.string.share_dialog_kakao
    ShareChannel.INSTAGRAM -> Res.string.share_dialog_instagram
    ShareChannel.LINK -> Res.string.share_dialog_copy_link
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ShareDialogPreview() {
    PickeTheme {
        ShareDialog(
            channels = ShareChannel.entries,
            onChannelClick = {},
            onDismiss = {}
        )
    }
}