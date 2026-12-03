package com.picke.presentation.ui.my.setting.alarm

import androidx.compose.runtime.Composable

interface NotificationPermissionChecker {

    suspend fun isGranted(): Boolean
}

@Composable
expect fun rememberNotificationPermissionChecker(): NotificationPermissionChecker