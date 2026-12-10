package com.picke.presentation.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_arrow_left
import com.picke.resources.ic_report
import com.picke.resources.ic_share
import com.picke.resources.logo_picke
import com.picke.resources.top_app_bar_back
import com.picke.resources.top_app_bar_logo
import com.picke.resources.top_app_bar_report
import com.picke.resources.top_app_bar_share
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object PickeTopAppBarDimens {
    val height = 48.dp
}

sealed interface PickeTopAppBarTitle {

    sealed interface TextTitle : PickeTopAppBarTitle {
        val text: String
    }

    data class Center(override val text: String) : TextTitle

    data class Start(override val text: String) : TextTitle

    data object Logo : PickeTopAppBarTitle
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickeTopAppBar(
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    title: PickeTopAppBarTitle? = null,
    onBackClick: (() -> Unit)? = null,
    backIconColor: Color = PickeTheme.colors.textDefault,
    titleColor: Color = PickeTheme.colors.textDefault,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val contentColor = LocalContentColor.current

    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = backgroundColor,
        navigationIconContentColor = backIconColor,
        titleContentColor = titleColor,
        actionIconContentColor = contentColor
    )
    val titleContent: @Composable () -> Unit = {
        if (title != null) {
            TopAppBarTitleContent(title = title, color = titleColor)
        }
    }
    val navigationIcon: @Composable () -> Unit = {
        if (onBackClick != null) {
            TopAppBarBackButton(onClick = onBackClick, tint = backIconColor)
        }
    }

    if (title is PickeTopAppBarTitle.Center) {
        CenterAlignedTopAppBar(
            title = titleContent,
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            expandedHeight = PickeTopAppBarDimens.height,
            windowInsets = WindowInsets(0.dp),
            colors = colors
        )
    } else {
        TopAppBar(
            title = titleContent,
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            expandedHeight = PickeTopAppBarDimens.height,
            windowInsets = WindowInsets(0.dp),
            colors = colors
        )
    }
}

@Composable
fun PickeTopAppBarAction(
    icon: DrawableResource,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = PickeTheme.colors.textDefault,
    disabledTint: Color = PickeTheme.colors.colorTextDisabled
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(ComponentNumberTokens.iconLg),
            tint = if (enabled) tint else disabledTint
        )
    }
}

@Composable
fun PickeTopAppBarTextAction(
    icon: DrawableResource,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clickable(interactionSource = null, indication = null, onClick = onClick)
            .padding(SpacingTokens.s12),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(ComponentNumberTokens.iconSm),
            tint = PickeTheme.colors.iconPrimaryDefault
        )
        Text(
            text = text,
            color = PickeTheme.colors.textPrimary,
            style = PickeTheme.typography.captionMdBold
        )
    }
}

@Composable
private fun TopAppBarTitleContent(
    title: PickeTopAppBarTitle,
    color: Color,
    modifier: Modifier = Modifier
) {
    when (title) {
        is PickeTopAppBarTitle.TextTitle -> TopAppBarTitleText(text = title.text, color = color, modifier = modifier)

        PickeTopAppBarTitle.Logo -> {
            Icon(
                painter = painterResource(Res.drawable.logo_picke),
                contentDescription = stringResource(Res.string.top_app_bar_logo),
                modifier = modifier,
                tint = PickeTheme.colors.iconGrayDefault
            )
        }
    }
}

@Composable
private fun TopAppBarTitleText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
        style = PickeTheme.typography.headingSm
    )
}

@Composable
private fun TopAppBarBackButton(
    onClick: () -> Unit,
    tint: Color,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(Res.drawable.ic_arrow_left),
            contentDescription = stringResource(Res.string.top_app_bar_back),
            modifier = Modifier.size(ComponentNumberTokens.iconLg),
            tint = tint
        )
    }
}

@Preview(name = "가운데 제목", showBackground = true)
@Composable
private fun PickeTopAppBarCenterPreview() {
    PickeTheme {
        PickeTopAppBar(
            backgroundColor = PickeTheme.colors.backgroundBeige,
            title = PickeTopAppBarTitle.Center("서비스 이용약관"),
            onBackClick = {},
            actions = {
                PickeTopAppBarAction(
                    icon = Res.drawable.ic_share,
                    contentDescription = stringResource(Res.string.top_app_bar_share),
                    onClick = {}
                )
            }
        )
    }
}

@Preview(name = "왼쪽 제목", showBackground = true)
@Composable
private fun PickeTopAppBarStartPreview() {
    PickeTheme {
        PickeTopAppBar(
            backgroundColor = PickeTheme.colors.backgroundBeige,
            title = PickeTopAppBarTitle.Start("배틀 제목"),
            onBackClick = {}
        )
    }
}

@Preview(name = "글자 버튼", showBackground = true)
@Composable
private fun PickeTopAppBarTextActionPreview() {
    PickeTheme {
        PickeTopAppBar(
            backgroundColor = PickeTheme.colors.backgroundBeige,
            title = PickeTopAppBarTitle.Center(DummyData.dummyPerspectiveBattle.battleTitle),
            onBackClick = {},
            actions = {
                PickeTopAppBarTextAction(
                    icon = Res.drawable.ic_report,
                    text = stringResource(Res.string.top_app_bar_report),
                    onClick = {}
                )
            }
        )
    }
}

@Preview(name = "로고", showBackground = true)
@Composable
private fun PickeTopAppBarLogoPreview() {
    PickeTheme {
        PickeTopAppBar(
            backgroundColor = PickeTheme.colors.backgroundBeige,
            title = PickeTopAppBarTitle.Logo
        )
    }
}