package com.picke.presentation.ui.my.setting.alarm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberNotificationPermissionChecker(): NotificationPermissionChecker =
    remember { WebNotificationPermissionChecker() }

private class WebNotificationPermissionChecker : NotificationPermissionChecker {

    override suspend fun isGranted(): Boolean = true
}