package com.picke.presentation.ui.my.philosophertype.model

import com.picke.presentation.share.KakaoShareContent

internal sealed interface PhilosopherTypeMutation {

    sealed interface RequestFinished : PhilosopherTypeMutation

    data object RequestFailed : RequestFinished

    data class PhilosopherTypeLoaded(val philosopherType: PhilosopherTypeUiModel?) :
        PhilosopherTypeMutation

    data object PhilosopherTypeLoadFailed : PhilosopherTypeMutation

    data class ShareContentLoaded(
        val shareUrl: String,
        val kakaoShareContent: KakaoShareContent?
    ) : RequestFinished
}