package com.picke.presentation.ui.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object PickeTabBarDimens {
    val mediumTabMinHeight = 44.dp
    val smallTabMinHeight = 32.dp
    val selectedBorderWidth = 3.dp
}

enum class PickeTabBarSize {
    MEDIUM,
    SMALL
}

@Composable
fun PickeTabBar(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isScrollable: Boolean = false,
    size: PickeTabBarSize = PickeTabBarSize.MEDIUM
) {
    val borderColor = PickeTheme.colors.colorBorderGray

    val scrollModifier =
        if (isScrollable) Modifier.horizontalScroll(rememberScrollState()) else Modifier

    Row(
        modifier = modifier
            .fillMaxWidth()
            .bottomBorder(color = borderColor, width = ComponentNumberTokens.borderWidthRegular)
            .then(scrollModifier)
    ) {
        tabs.forEachIndexed { index, tab ->
            PickeTab(
                text = tab,
                isSelected = index == selectedTabIndex,
                onClick = { onTabSelected(index) },
                modifier = if (isScrollable) Modifier else Modifier.weight(1f),
                size = size,
                horizontalPadding = if (isScrollable) SpacingTokens.s16 else SpacingTokens.s8
            )
        }
    }
}

@Composable
private fun PickeTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: PickeTabBarSize = PickeTabBarSize.MEDIUM,
    horizontalPadding: Dp = SpacingTokens.s8
) {
    val borderColor =
        if (isSelected) PickeTheme.colors.colorBorderPrimary else PickeTheme.colors.colorBorderGray
    val textColor =
        if (isSelected) PickeTheme.colors.colorTextPrimary else PickeTheme.colors.colorTextMuted

    val minHeight = when (size) {
        PickeTabBarSize.MEDIUM -> PickeTabBarDimens.mediumTabMinHeight

        PickeTabBarSize.SMALL -> PickeTabBarDimens.smallTabMinHeight
    }
    val borderWidth =
        if (isSelected) PickeTabBarDimens.selectedBorderWidth else ComponentNumberTokens.borderWidthRegular

    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
            .bottomBorder(color = borderColor, width = borderWidth)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = PickeTheme.typography.bodySmMedium
        )
    }
}

private fun Modifier.bottomBorder(color: Color, width: Dp): Modifier = drawBehind {
    val strokeHeight = width.toPx()
    drawRect(
        color = color,
        topLeft = Offset(x = 0f, y = size.height - strokeHeight),
        size = Size(width = size.width, height = strokeHeight)
    )
}

@Preview(name = "고정 탭", showBackground = true)
@Composable
private fun PickeTabBarPreview() {
    PickeTheme {
        PickeTabBar(
            tabs = listOf("전체", "변기는 변기다", "예술이다"),
            selectedTabIndex = 0,
            onTabSelected = {}
        )
    }
}

@Preview(name = "스크롤 탭", showBackground = true)
@Composable
private fun PickeTabBarScrollablePreview() {
    PickeTheme {
        PickeTabBar(
            tabs = listOf("전체", "철학", "사회", "문학", "과학", "예술", "역사"),
            selectedTabIndex = 2,
            onTabSelected = {},
            isScrollable = true
        )
    }
}

@Preview(name = "작은 탭", showBackground = true)
@Composable
private fun PickeTabBarSmallPreview() {
    PickeTheme {
        PickeTabBar(
            tabs = listOf("전체", "철학", "문학", "예술", "과학", "사회", "역사"),
            selectedTabIndex = 0,
            onTabSelected = {},
            size = PickeTabBarSize.SMALL
        )
    }
}