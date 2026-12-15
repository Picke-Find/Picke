package com.picke.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.picke.presentation.App
import com.picke.presentation.deeplink.DeepLinkInbox
import com.picke.presentation.notification.PushInbox

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        receiveDeepLink(intent)
        receiveNotificationTap(intent)
        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receiveDeepLink(intent)
        receiveNotificationTap(intent)
    }

    private fun receiveDeepLink(intent: Intent) {
        val url = intent.dataString ?: return
        DeepLinkInbox.receive(url)
        intent.data = null
    }

    private fun receiveNotificationTap(intent: Intent) {
        val pushData = intent.getBundleExtra(EXTRA_PUSH_DATA) ?: return
        val data = pushData.keySet().associateWith { key -> pushData.getString(key).orEmpty() }
        PushInbox.receiveNotificationTap(data)
        intent.removeExtra(EXTRA_PUSH_DATA)
    }
}