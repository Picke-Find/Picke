package com.picke.presentation.ui.my.setting.alarm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNUserNotificationCenter

private val AUTHORIZATION_OPTIONS =
    UNAuthorizationOptionAlert or UNAuthorizationOptionBadge or UNAuthorizationOptionSound

@Composable
actual fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): NotificationPermissionLauncher {
    val coroutineScope = rememberCoroutineScope()

    val currentOnResult by rememberUpdatedState(onResult)

    return remember(coroutineScope) {
        IosNotificationPermissionLauncher(
            coroutineScope = coroutineScope,
            onResult = { isGranted -> currentOnResult(isGranted) }
        )
    }
}

private class IosNotificationPermissionLauncher(
    private val coroutineScope: CoroutineScope,
    private val onResult: (Boolean) -> Unit
) : NotificationPermissionLauncher {

    override fun launch() {
        UNUserNotificationCenter.currentNotificationCenter()
            .requestAuthorizationWithOptions(AUTHORIZATION_OPTIONS) { isGranted, _ ->
                coroutineScope.launch { onResult(isGranted) }
            }
    }
}