package com.picke.presentation.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import com.picke.resources.Res
import com.picke.resources.push_channel_description
import com.picke.resources.push_channel_name
import com.picke.resources.push_default_title
import org.jetbrains.compose.resources.getString

private const val CHANNEL_ID = "picke_default"
private const val KEY_TITLE = "title"
private const val KEY_BODY = "body"

suspend fun createPushNotificationChannel(context: Context) {
    val channel = NotificationChannel(
        CHANNEL_ID,
        getString(Res.string.push_channel_name),
        NotificationManager.IMPORTANCE_HIGH
    )
    channel.description = getString(Res.string.push_channel_description)
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}

suspend fun buildPushNotification(
    context: Context,
    data: Map<String, String>,
    smallIcon: Int,
    contentIntent: PendingIntent
): Notification {
    val title = data[KEY_TITLE] ?: getString(Res.string.push_default_title)
    val body = data[KEY_BODY].orEmpty()

    return Notification.Builder(context, CHANNEL_ID)
        .setSmallIcon(smallIcon)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(Notification.BigTextStyle().bigText(body))
        .setAutoCancel(true)
        .setContentIntent(contentIntent)
        .build()
}