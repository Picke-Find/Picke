package com.picke.presentation.ui.my.setting.policy

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun PolicyWebView(
    url: String,
    onLoadFinished: () -> Unit,
    onLoadFailed: () -> Unit,
    modifier: Modifier = Modifier
)