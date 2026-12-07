package com.picke.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.alarm.usecase.GetUnreadAlarmStatusUseCase
import com.picke.domain.feature.attendance.usecase.CheckAttendanceUseCase
import com.picke.domain.feature.attendance.usecase.GetWeeklyAttendanceUseCase
import com.picke.domain.feature.home.usecase.HomeUseCases
import com.picke.domain.feature.perspective.usecase.GetWeeklyBestPerspectivesUseCase
import com.picke.presentation.ui.alarm.AlarmChangeBus
import com.picke.presentation.ui.alarm.model.AlarmChange
import com.picke.presentation.ui.home.model.HomeMutation
import com.picke.presentation.ui.home.model.HomeUiAction
import com.picke.presentation.ui.home.model.HomeUiEvent
import com.picke.presentation.ui.home.model.HomeUiState
import com.picke.presentation.ui.home.model.toUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val BEST_BATTLE_COUNT = 3
private const val BEST_COMMENT_COUNT = 3

class HomeViewModel(
    private val homeUseCases: HomeUseCases,
    private val getWeeklyBestPerspectivesUseCase: GetWeeklyBestPerspectivesUseCase,
    private val getUnreadAlarmStatusUseCase: GetUnreadAlarmStatusUseCase,
    private val getWeeklyAttendanceUseCase: GetWeeklyAttendanceUseCase,
    private val checkAttendanceUseCase: CheckAttendanceUseCase,
    private val alarmChangeBus: AlarmChangeBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<HomeUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<HomeUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchHome()
        fetchAlarmStatus()
        fetchAttendance()
        observeAlarmChanges()
    }

    fun onAction(action: HomeUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: HomeUiState, action: HomeUiAction) {
        when (action) {
            is HomeUiAction.StateOnly -> Unit

            HomeUiAction.AlarmClick -> sendEvent(HomeUiEvent.NavigateToAlarm)

            HomeUiAction.Refresh -> refresh(state)

            is HomeUiAction.BattleClick -> sendEvent(HomeUiEvent.NavigateToBattle(action.battleId))
        }
    }

    private fun sendEvent(event: HomeUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchHome() {
        viewModelScope.launch {
            val homeDeferred = async { homeUseCases.fetchHomeDataUseCase() }
            val weeklyBestDeferred = async { getWeeklyBestPerspectivesUseCase() }
            val home = homeDeferred.await().getOrNull()
            val weeklyBest = weeklyBestDeferred.await().getOrNull()

            if (home == null || weeklyBest == null) {
                _uiState.update { reduce(it, HomeMutation.HomeLoadFailed) }
                sendEvent(HomeUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val mutation = HomeMutation.HomeLoaded(
                editorPicks = home.editorPicks.map { it.toUiModel() },
                trendingBattles = home.trendingBattles.map { it.toUiModel() },
                bestBattles = home.bestBattles.take(BEST_BATTLE_COUNT).map { it.toUiModel() },
                bestComments = weeklyBest.items.take(BEST_COMMENT_COUNT).map { it.toUiModel() },
                newBattles = home.newBattles.map { it.toUiModel() }
            )
            _uiState.update { reduce(it, mutation) }
        }
    }

    private fun observeAlarmChanges() {
        viewModelScope.launch {
            alarmChangeBus.changes.collect { change ->
                when (change) {
                    is AlarmChange.UnreadStatusUpdated -> {
                        val mutation = HomeMutation.AlarmStatusLoaded(change.hasUnread)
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
                    _uiState.update { reduce(it, HomeMutation.AlarmStatusLoaded(hasUnread)) }
                }
        }
    }

    private fun fetchAttendance() {
        viewModelScope.launch {
            if (checkAttendanceUseCase().isFailure) return@launch

            val attendanceUiModel =
                getWeeklyAttendanceUseCase().getOrNull()?.toUiModel() ?: return@launch
            _uiState.update { reduce(it, HomeMutation.AttendanceLoaded(attendanceUiModel)) }
        }
    }

    private fun refresh(state: HomeUiState) {
        if (state.isRefreshing) return

        fetchHome()
        fetchAlarmStatus()
    }
}