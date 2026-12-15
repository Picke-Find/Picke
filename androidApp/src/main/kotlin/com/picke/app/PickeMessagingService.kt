package com.picke.app

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.picke.presentation.notification.PushInbox
import com.picke.presentation.notification.buildPushNotification
import kotlinx.coroutines.runBlocking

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
        showNotification(message.data)
    }

    private fun showNotification(data: Map<String, String>) {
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
        val notification = runBlocking {
            buildPushNotification(
                context = this@PickeMessagingService,
                data = data,
                smallIcon = R.drawable.ic_bell,
                contentIntent = pendingIntent
            )
        }

        getSystemService(NotificationManager::class.java).notify(requestCode, notification)
    }
}