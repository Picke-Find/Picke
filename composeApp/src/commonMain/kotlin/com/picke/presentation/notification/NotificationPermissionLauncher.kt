package com.picke.presentation.notification

import androidx.compose.runtime.Composable

interface NotificationPermissionLauncher {

    fun launch()
}

@Composable
expect fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): NotificationPermissionLauncher