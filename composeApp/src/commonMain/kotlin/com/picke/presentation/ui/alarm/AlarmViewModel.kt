package com.picke.presentation.ui.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.picke.domain.feature.alarm.usecase.GetAlarmsUseCase
import com.picke.domain.feature.alarm.usecase.GetUnreadAlarmStatusUseCase
import com.picke.domain.feature.alarm.usecase.ReadAlarmUseCase
import com.picke.domain.feature.alarm.usecase.ReadAllAlarmsUseCase
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.alarm.model.AlarmCategory
import com.picke.presentation.ui.alarm.model.AlarmChange
import com.picke.presentation.ui.alarm.model.AlarmMutation
import com.picke.presentation.ui.alarm.model.AlarmTarget
import com.picke.presentation.ui.alarm.model.AlarmUiAction
import com.picke.presentation.ui.alarm.model.AlarmUiEvent
import com.picke.presentation.ui.alarm.model.AlarmUiModel
import com.picke.presentation.ui.alarm.model.AlarmUiState
import com.picke.presentation.ui.alarm.model.toUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AlarmViewModel(
    private val getAlarmsUseCase: GetAlarmsUseCase,
    private val getUnreadAlarmStatusUseCase: GetUnreadAlarmStatusUseCase,
    private val readAlarmUseCase: ReadAlarmUseCase,
    private val readAllAlarmsUseCase: ReadAllAlarmsUseCase,
    private val alarmChangeBus: AlarmChangeBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlarmUiState())
    val uiState: StateFlow<AlarmUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<AlarmUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<AlarmUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists =
        CursorPagingCache(viewModelScope) { category: AlarmCategory, cursor, size ->
            getAlarmsUseCase(
                category = category.apiValue,
                cursor = cursor,
                size = size
            ).map { page -> page.toCursorPage { it.toUiModel() } }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val alarms: Flow<PagingData<AlarmUiModel>> = _uiState
        .map { it.selectedCategory }
        .distinctUntilChanged()
        .flatMapLatest { category -> pagingLists.get(category) }

    init {
        fetchAlarmStatus()
        observeUnreadStatus()
    }

    fun onAction(action: AlarmUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: AlarmUiState, action: AlarmUiAction) {
        when (action) {
            is AlarmUiAction.StateOnly -> Unit

            AlarmUiAction.BackClick -> sendEvent(AlarmUiEvent.NavigateBack)

            AlarmUiAction.ReadAllClick -> readAllAlarms(state)

            is AlarmUiAction.AlarmClick -> openAlarm(action.item)
        }
    }

    private fun sendEvent(event: AlarmUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observeUnreadStatus() {
        viewModelScope.launch {
            _uiState
                .mapNotNull { it.hasUnread }
                .distinctUntilChanged()
                .collect { hasUnread ->
                    alarmChangeBus.send(AlarmChange.UnreadStatusUpdated(hasUnread))
                }
        }
    }

    private fun fetchAlarmStatus() {
        viewModelScope.launch {
            getUnreadAlarmStatusUseCase()
                .onSuccess { hasUnread ->
                    _uiState.update { reduce(it, AlarmMutation.AlarmStatusLoaded(hasUnread)) }
                }
        }
    }

    private fun readAllAlarms(state: AlarmUiState) {
        if (!state.isReadAllEnabled) return
        val markAsRead = pagingLists.updateItems { item -> item.copy(isRead = true) }

        viewModelScope.launch {
            readAllAlarmsUseCase()
                .onSuccess {
                    _uiState.update { reduce(it, AlarmMutation.AllAlarmsRead) }
                }
                .onFailure {
                    pagingLists.cancelUpdate(markAsRead)
                    val mutation = AlarmMutation.AllAlarmsReadFailed(state.hasUnread)
                    _uiState.update { reduce(it, mutation) }
                    sendEvent(AlarmUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun openAlarm(item: AlarmUiModel) {
        if (!item.isRead) readAlarm(item.notificationId)

        val event = item.navigationEvent() ?: return
        sendEvent(event)
    }

    private fun readAlarm(notificationId: Long) {
        viewModelScope.launch {
            readAlarmUseCase(notificationId)
                .onSuccess {
                    pagingLists.updateItems { item ->
                        if (item.notificationId == notificationId) {
                            item.copy(isRead = true)
                        } else {
                            item
                        }
                    }
                    fetchAlarmStatus()
                }
        }
    }

    private fun AlarmUiModel.navigationEvent(): AlarmUiEvent? = when (target) {
        is AlarmTarget.Battle -> AlarmUiEvent.NavigateToBattle(target.battleId)

        is AlarmTarget.Comment -> {
            AlarmUiEvent.NavigateToComment(target.perspectiveId, target.commentId)
        }

        AlarmTarget.TodayBattle -> AlarmUiEvent.NavigateToTodayBattle

        AlarmTarget.Point -> AlarmUiEvent.NavigateToPoint

        AlarmTarget.NoticeEventDetail -> {
            AlarmUiEvent.NavigateToNoticeEventDetail(category, notificationId)
        }

        AlarmTarget.None -> null
    }
}