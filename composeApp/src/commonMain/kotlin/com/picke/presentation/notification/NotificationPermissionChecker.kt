package com.picke.presentation.notification

import androidx.compose.runtime.Composable

interface NotificationPermissionChecker {

    suspend fun isGranted(): Boolean
}

@Composable
expect fun rememberNotificationPermissionChecker(): NotificationPermissionChecker