package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.comment_menu_delete
import com.picke.resources.comment_menu_edit
import com.picke.resources.comment_menu_report
import com.picke.resources.ic_bell
import com.picke.resources.ic_edit
import com.picke.resources.ic_more
import com.picke.resources.ic_trash
import com.picke.resources.more
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object PickeMoreMenuDimens {
    val itemMinWidth = 70.dp
    val itemMinHeight = 34.dp
    val itemCornerRadius = 24.dp
}

data class PickeMoreMenuItem(
    val icon: DrawableResource,
    val text: StringResource,
    val onClick: () -> Unit
)

@Composable
fun PickeMoreMenu(
    items: List<PickeMoreMenuItem>,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(
            onClick = { isExpanded = true },
            modifier = Modifier.size(ComponentNumberTokens.iconLg)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_more),
                contentDescription = stringResource(Res.string.more),
                tint = PickeTheme.colors.textMuted
            )
        }

        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                items.forEach { item ->
                    PickeMoreMenuButton(
                        item = item,
                        onClick = {
                            isExpanded = false
                            item.onClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PickeMoreMenuButton(
    item: PickeMoreMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .widthIn(min = PickeMoreMenuDimens.itemMinWidth)
            .heightIn(min = PickeMoreMenuDimens.itemMinHeight)
            .clip(RoundedCornerShape(PickeMoreMenuDimens.itemCornerRadius))
            .background(PickeTheme.colors.buttonIconBackgroundDefault)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingTokens.s6),
        horizontalArrangement = Arrangement.spacedBy(
            SpacingTokens.s4,
            Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(item.icon),
            contentDescription = null,
            tint = PickeTheme.colors.iconGrayInverse
        )
        Text(
            text = stringResource(item.text),
            color = PickeTheme.colors.iconGrayInverse,
            style = PickeTheme.typography.bodyXsMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeMoreMenuButtonPreview() {
    PickeTheme {
        Column(
            modifier = Modifier.padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
        ) {
            PickeMoreMenuButton(
                item = PickeMoreMenuItem(
                    icon = Res.drawable.ic_trash,
                    text = Res.string.comment_menu_delete,
                    onClick = {}
                ),
                onClick = {}
            )
            PickeMoreMenuButton(
                item = PickeMoreMenuItem(
                    icon = Res.drawable.ic_edit,
                    text = Res.string.comment_menu_edit,
                    onClick = {}
                ),
                onClick = {}
            )
            PickeMoreMenuButton(
                item = PickeMoreMenuItem(
                    icon = Res.drawable.ic_bell,
                    text = Res.string.comment_menu_report,
                    onClick = {}
                ),
                onClick = {}
            )
        }
    }
}