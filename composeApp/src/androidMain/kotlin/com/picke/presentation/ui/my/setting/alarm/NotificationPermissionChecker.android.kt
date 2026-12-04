package com.picke.presentation.ui.my.setting.alarm

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat

@Composable
actual fun rememberNotificationPermissionChecker(): NotificationPermissionChecker {
    val applicationContext = LocalContext.current.applicationContext

    return remember(applicationContext) { AndroidNotificationPermissionChecker(applicationContext) }
}

private class AndroidNotificationPermissionChecker(
    private val context: Context
) : NotificationPermissionChecker {

    override suspend fun isGranted(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()
}