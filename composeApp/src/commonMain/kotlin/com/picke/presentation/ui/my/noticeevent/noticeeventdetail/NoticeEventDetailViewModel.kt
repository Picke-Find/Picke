package com.picke.presentation.ui.my.noticeevent.noticeeventdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.alarm.usecase.GetAlarmDetailUseCase
import com.picke.domain.feature.alarm.usecase.ReadAlarmUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailMutation
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiAction
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiEvent
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiState
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NoticeEventDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getAlarmDetailUseCase: GetAlarmDetailUseCase,
    private val readAlarmUseCase: ReadAlarmUseCase
) : ViewModel() {

    private val notificationId: Long =
        checkNotNull(savedStateHandle.get<Long>(AppRoute.ARG_NOTIFICATION_ID))

    private val selectedTab: NoticeEventTab =
        NoticeEventTab.from(checkNotNull(savedStateHandle.get<String>(AppRoute.ARG_NOTICE_EVENT_TAB)))

    private val _uiState = MutableStateFlow(NoticeEventDetailUiState(selectedTab = selectedTab))
    val uiState: StateFlow<NoticeEventDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<NoticeEventDetailUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<NoticeEventDetailUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchDetail()
    }

    fun onAction(action: NoticeEventDetailUiAction) {
        when (action) {
            NoticeEventDetailUiAction.BackClick -> sendEvent(NoticeEventDetailUiEvent.NavigateBack)

            is NoticeEventDetailUiAction.TabSelect -> selectTab(action.tab)

            NoticeEventDetailUiAction.ListClick -> sendEvent(NoticeEventDetailUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: NoticeEventDetailUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun selectTab(tab: NoticeEventTab) {
        if (tab == selectedTab) {
            sendEvent(NoticeEventDetailUiEvent.NavigateBack)
            return
        }

        sendEvent(NoticeEventDetailUiEvent.NavigateToNoticeEvent(tab))
    }

    private fun fetchDetail() {
        viewModelScope.launch {
            getAlarmDetailUseCase(notificationId)
                .onSuccess { alarmDetail ->
                    val mutation = NoticeEventDetailMutation.DetailLoaded(alarmDetail.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                    if (!alarmDetail.isRead) readAlarmUseCase(notificationId)
                }
                .onFailure {
                    _uiState.update { reduce(it, NoticeEventDetailMutation.DetailLoadFailed) }
                    sendEvent(NoticeEventDetailUiEvent.ShowLoadFailedToast)
                }
        }
    }
}