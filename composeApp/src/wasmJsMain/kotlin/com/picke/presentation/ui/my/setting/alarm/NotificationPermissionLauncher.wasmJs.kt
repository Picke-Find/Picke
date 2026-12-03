package com.picke.presentation.ui.my.setting.alarm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

@Composable
actual fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): NotificationPermissionLauncher {
    val currentOnResult by rememberUpdatedState(onResult)

    return remember {
        WebNotificationPermissionLauncher(onResult = { isGranted -> currentOnResult(isGranted) })
    }
}

private class WebNotificationPermissionLauncher(
    private val onResult: (Boolean) -> Unit
) : NotificationPermissionLauncher {

    override fun launch() {
        onResult(false)
    }
}