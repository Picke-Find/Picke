package com.picke.ios

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.ComposeUIViewController
import com.picke.presentation.App
import com.picke.presentation.share.KakaoShareBridge
import com.picke.presentation.share.LocalKakaoShareBridge

fun MainViewController(kakaoShareBridge: KakaoShareBridge) = ComposeUIViewController {
    CompositionLocalProvider(LocalKakaoShareBridge provides kakaoShareBridge) {
        App()
    }
}