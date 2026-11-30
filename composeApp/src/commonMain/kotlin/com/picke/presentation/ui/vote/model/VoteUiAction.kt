package com.picke.presentation.ui.vote.model

import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel

sealed interface VoteUiAction {

    sealed interface StateOnly : VoteUiAction

    sealed interface SideEffectOnly : VoteUiAction

    data object BackClick : SideEffectOnly

    data object ShareClick : VoteUiAction

    data class OptionSelect(val optionId: Long) : StateOnly

    data object SubmitClick : VoteUiAction

    data class ShareChannelClick(val channel: ShareChannel) : VoteUiAction

    data object ShareDismiss : StateOnly

    data object PointShortageConfirm : StateOnly

    data object PointShortageDismiss : StateOnly

    data class InstagramCaptureReceive(val image: ImageBitmap?) : VoteUiAction
}