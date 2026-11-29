package com.picke.presentation.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme

internal expect fun isPullToRefreshSupported(): Boolean

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickePullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val pullToRefreshState = rememberPullToRefreshState()
    val isEnabled = remember { isPullToRefreshSupported() }

    Box(
        modifier = modifier.pullToRefresh(
            isRefreshing = isRefreshing,
            state = pullToRefreshState,
            enabled = isEnabled,
            onRefresh = onRefresh
        )
    ) {
        content()

        PullToRefreshDefaults.Indicator(
            state = pullToRefreshState,
            isRefreshing = isRefreshing,
            modifier = Modifier.align(Alignment.TopCenter),
            containerColor = PickeTheme.colors.surfaceBeigeDefault,
            color = PickeTheme.colors.primary500
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickePullToRefreshBoxPreview() {
    PickeTheme {
        PickePullToRefreshBox(
            isRefreshing = true,
            onRefresh = {},
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "본문",
                modifier = Modifier.align(Alignment.Center),
                style = PickeTheme.typography.bodySmRegular
            )
        }
    }
}