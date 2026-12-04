package com.picke.presentation.ui.my.setting.alarm

import androidx.compose.runtime.Composable

interface NotificationPermissionLauncher {

    fun launch()
}

@Composable
expect fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): NotificationPermissionLauncher