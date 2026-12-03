package com.picke.presentation.ui.my.setting.alarm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume

private val GRANTED_STATUSES = setOf(
    UNAuthorizationStatusAuthorized,
    UNAuthorizationStatusProvisional,
    UNAuthorizationStatusEphemeral
)

@Composable
actual fun rememberNotificationPermissionChecker(): NotificationPermissionChecker =
    remember { IosNotificationPermissionChecker() }

private class IosNotificationPermissionChecker : NotificationPermissionChecker {

    override suspend fun isGranted(): Boolean = suspendCancellableCoroutine { continuation ->
        UNUserNotificationCenter.currentNotificationCenter()
            .getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                continuation.resume(status in GRANTED_STATUSES)
            }
    }
}