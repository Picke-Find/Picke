package com.picke.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.picke.presentation.App
import com.picke.presentation.deeplink.DeepLinkInbox

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        receiveDeepLink(intent)
        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receiveDeepLink(intent)
    }

    private fun receiveDeepLink(intent: Intent) {
        val url = intent.dataString ?: return
        DeepLinkInbox.receive(url)
        intent.data = null
    }
}