package com.picke.app

import android.app.Application
import com.kakao.sdk.common.KakaoSdk
import com.picke.config.AppConfig

class PickeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        KakaoSdk.init(this, AppConfig.KAKAO_DEBUG_APPKEY)
    }
}