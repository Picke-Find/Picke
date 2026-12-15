package com.picke.presentation.notification

import com.picke.presentation.deeplink.DeepLinkInbox
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PushInbox {

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    fun receiveToken(token: String) {
        _token.value = token
    }

    fun receiveNotificationTap(data: Map<String, String>) {
        val route = pushRoute(data) ?: return
        DeepLinkInbox.receive(route)
    }
}