package com.picke.presentation.ui.my

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.alarm.usecase.GetUnreadAlarmStatusUseCase
import com.picke.domain.feature.mypage.usecase.GetMyPageInfoUseCase
import com.picke.presentation.ui.alarm.AlarmChangeBus
import com.picke.presentation.ui.alarm.model.AlarmChange
import com.picke.presentation.ui.my.model.MyMutation
import com.picke.presentation.ui.my.model.MyUiAction
import com.picke.presentation.ui.my.model.MyUiEvent
import com.picke.presentation.ui.my.model.MyUiState
import com.picke.presentation.ui.my.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyViewModel(
    private val getMyPageInfoUseCase: GetMyPageInfoUseCase,
    private val getUnreadAlarmStatusUseCase: GetUnreadAlarmStatusUseCase,
    private val alarmChangeBus: AlarmChangeBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyUiState())
    val uiState: StateFlow<MyUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchMyPage()
        fetchAlarmStatus()
        observeAlarmChanges()
    }

    fun onAction(action: MyUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyUiState, action: MyUiAction) {
        when (action) {
            MyUiAction.AlarmClick -> sendEvent(MyUiEvent.NavigateToAlarm)

            MyUiAction.SettingClick -> sendEvent(MyUiEvent.NavigateToSetting)

            MyUiAction.PointClick -> sendEvent(MyUiEvent.NavigateToPoint)

            MyUiAction.PhilosopherTypeClick -> sendEvent(MyUiEvent.NavigateToPhilosopherType)

            MyUiAction.DiscussionHistoryClick -> sendEvent(MyUiEvent.NavigateToDiscussionHistory)

            MyUiAction.ContentHistoryClick -> sendEvent(MyUiEvent.NavigateToContentHistory)

            MyUiAction.NoticeEventClick -> sendEvent(MyUiEvent.NavigateToNoticeEvent)

            MyUiAction.TicketClick -> sendEvent(MyUiEvent.NavigateToTicket)

            MyUiAction.Refresh -> refresh(state)
        }
    }

    private fun sendEvent(event: MyUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchMyPage() {
        viewModelScope.launch {
            getMyPageInfoUseCase()
                .onSuccess { myPage ->
                    _uiState.update { reduce(it, MyMutation.MyPageLoaded(myPage.toUiModel())) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyMutation.MyPageLoadFailed) }
                    sendEvent(MyUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun observeAlarmChanges() {
        viewModelScope.launch {
            alarmChangeBus.changes.collect { change ->
                when (change) {
                    is AlarmChange.UnreadStatusUpdated -> {
                        val mutation = MyMutation.AlarmStatusLoaded(change.hasUnread)
                        _uiState.update { reduce(it, mutation) }
                    }
                }
            }
        }
    }

    private fun fetchAlarmStatus() {
        viewModelScope.launch {
            getUnreadAlarmStatusUseCase()
                .onSuccess { hasUnread ->
                    _uiState.update { reduce(it, MyMutation.AlarmStatusLoaded(hasUnread)) }
                }
        }
    }

    private fun refresh(state: MyUiState) {
        if (state.isRefreshing) return

        fetchMyPage()
        fetchAlarmStatus()
    }
}