package com.picke.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.picke.presentation.notification.PushInbox

private const val CHANNEL_ID = "picke_default"
private const val KEY_TITLE = "title"
private const val KEY_BODY = "body"
internal const val EXTRA_PUSH_DATA = "push_data"

class PickeMessagingService : FirebaseMessagingService() {

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        PushInbox.receiveToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = data[KEY_TITLE] ?: getString(R.string.push_default_title)
        val body = data[KEY_BODY].orEmpty()

        showNotification(title, body, data)
    }

    private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val pushData = Bundle()
        data.forEach { (key, value) -> pushData.putString(key, value) }
        val intent = Intent(this, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_PUSH_DATA, pushData)
        val requestCode = System.currentTimeMillis().toInt()
        val pendingIntent = PendingIntent.getActivity(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        getSystemService(NotificationManager::class.java).notify(requestCode, notification)
    }
}

internal fun Context.createPushNotificationChannel() {
    val channel = NotificationChannel(
        CHANNEL_ID,
        getString(R.string.push_channel_name),
        NotificationManager.IMPORTANCE_HIGH
    )
    channel.description = getString(R.string.push_channel_description)
    getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}