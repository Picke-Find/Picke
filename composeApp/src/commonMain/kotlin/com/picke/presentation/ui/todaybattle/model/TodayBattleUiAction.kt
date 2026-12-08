package com.picke.presentation.ui.todaybattle.model

import androidx.compose.ui.graphics.ImageBitmap
import com.picke.presentation.ui.component.dialog.ShareChannel

sealed interface TodayBattleUiAction {

    sealed interface StateOnly : TodayBattleUiAction

    sealed interface SideEffectOnly : TodayBattleUiAction

    data object BackClick : SideEffectOnly

    data object ShareClick : TodayBattleUiAction

    data class OptionSelect(val optionId: Long) : StateOnly

    data object EnterClick : TodayBattleUiAction

    data class ShareChannelClick(val channel: ShareChannel) : TodayBattleUiAction

    data object ShareDismiss : StateOnly

    data class InstagramCaptureReceive(val image: ImageBitmap) : TodayBattleUiAction
}