package com.picke.app

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import com.kakao.sdk.common.KakaoSdk
import com.picke.config.AppConfig
import com.picke.presentation.notification.PushInbox

class PickeApplication : Application() {
    @Suppress("DEPRECATION")
    override fun onCreate() {
        super.onCreate()
        KakaoSdk.init(this, AppConfig.KAKAO_DEBUG_APPKEY)
        createPushNotificationChannel()
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            PushInbox.receiveToken(token)
        }
    }
}