package com.picke.ios

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.ComposeUIViewController
import com.picke.presentation.App
import com.picke.presentation.ui.vote.KakaoShareBridge
import com.picke.presentation.ui.vote.LocalKakaoShareBridge

fun MainViewController(kakaoShareBridge: KakaoShareBridge) = ComposeUIViewController {
    CompositionLocalProvider(LocalKakaoShareBridge provides kakaoShareBridge) {
        App()
    }
}