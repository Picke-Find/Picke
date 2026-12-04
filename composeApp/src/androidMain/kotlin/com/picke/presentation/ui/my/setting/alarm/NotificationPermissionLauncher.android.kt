package com.picke.presentation.ui.my.setting.alarm

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): NotificationPermissionLauncher {
    val context = LocalContext.current

    val currentOnResult by rememberUpdatedState(onResult)

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            currentOnResult(isGranted)
        }

    return remember(context, permissionLauncher) {
        AndroidNotificationPermissionLauncher(
            context = context,
            permissionLauncher = permissionLauncher,
            onResult = { isGranted -> currentOnResult(isGranted) }
        )
    }
}

private class AndroidNotificationPermissionLauncher(
    private val context: Context,
    private val permissionLauncher: ActivityResultLauncher<String>,
    private val onResult: (Boolean) -> Unit
) : NotificationPermissionLauncher {

    override fun launch() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openNotificationSettings()
        }
    }

    private fun openNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        context.startActivity(intent)
        onResult(false)
    }
}