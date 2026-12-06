package com.picke.presentation.ui.my.philosophertype.model

import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel

sealed interface PhilosopherTypeUiAction {

    sealed interface StateOnly : PhilosopherTypeUiAction

    sealed interface SideEffectOnly : PhilosopherTypeUiAction

    data object BackClick : SideEffectOnly

    data object ShareClick : StateOnly

    data class ShareChannelClick(val channel: ShareChannel) : PhilosopherTypeUiAction

    data object ShareDismiss : StateOnly

    data class ShareCaptureReceive(val image: ImageBitmap) : PhilosopherTypeUiAction
}