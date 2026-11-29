package com.picke.presentation.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val UNSELECTED_ALPHA = 0.4f

@Composable
fun PickeBottomNavigationBar(
    selectedRoute: String?,
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedColor = PickeTheme.colors.textDefault

    val unselectedColor = selectedColor.copy(alpha = UNSELECTED_ALPHA)

    NavigationBar(
        modifier = modifier,
        containerColor = PickeTheme.colors.surfaceBeigeDefault
    ) {
        BottomNavItem.entries.forEach { item ->
            val title = stringResource(item.title)

            NavigationBarItem(
                selected = selectedRoute == item.route,
                onClick = { onItemClick(item) },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = title,
                        modifier = Modifier.size(ComponentNumberTokens.iconLg)
                    )
                },
                enabled = item.isAvailable,
                label = {
                    Text(
                        text = title,
                        style = PickeTheme.typography.captionLgMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = selectedColor,
                    selectedTextColor = selectedColor,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = unselectedColor,
                    unselectedTextColor = unselectedColor,
                    disabledIconColor = unselectedColor,
                    disabledTextColor = unselectedColor
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeBottomNavigationBarPreview() {
    PickeTheme {
        PickeBottomNavigationBar(
            selectedRoute = BottomNavItem.Home.route,
            onItemClick = {}
        )
    }
}