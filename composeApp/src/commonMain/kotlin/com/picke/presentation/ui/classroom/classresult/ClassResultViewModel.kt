package com.picke.presentation.ui.classroom.classresult

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.model.ClassResultBoard
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultInsightUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultMyActivityUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultMyReportUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultUseCase
import com.picke.domain.feature.classroom.usecase.RetryClassResultInsightUseCase
import com.picke.domain.feature.classroom.usecase.RetryClassResultMyReportUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.classresult.model.ClassResultMutation
import com.picke.presentation.ui.classroom.classresult.model.ClassResultTabContentUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiAction
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiEvent
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiState
import com.picke.presentation.ui.classroom.classresult.model.toUiModel
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import com.picke.presentation.ui.classroom.model.ClassRole
import com.picke.presentation.util.parseServerLocalDateTime
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassResultViewModel(
    savedStateHandle: SavedStateHandle,
    private val getClassResultUseCase: GetClassResultUseCase,
    private val getClassResultMyReportUseCase: GetClassResultMyReportUseCase,
    private val getClassResultInsightUseCase: GetClassResultInsightUseCase,
    private val getClassResultMyActivityUseCase: GetClassResultMyActivityUseCase,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val getClassBattleUseCase: GetClassBattleUseCase,
    private val retryClassResultInsightUseCase: RetryClassResultInsightUseCase,
    private val retryClassResultMyReportUseCase: RetryClassResultMyReportUseCase
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassResult>().classId

    private val _uiState = MutableStateFlow(ClassResultUiState())
    val uiState: StateFlow<ClassResultUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassResultUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassResultUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchClassResult()
    }

    fun onAction(action: ClassResultUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassResultUiState, action: ClassResultUiAction) {
        when (action) {
            is ClassResultUiAction.StateOnly -> Unit

            ClassResultUiAction.BackClick -> sendEvent(ClassResultUiEvent.NavigateBack)

            ClassResultUiAction.InsightRetryClick -> retryInsight(state)

            ClassResultUiAction.ReportRetryClick -> retryReport(state)

            ClassResultUiAction.MyOpinionClick -> sendEvent(ClassResultUiEvent.NavigateToClassMyOpinion(classId))
        }
    }

    private fun sendEvent(event: ClassResultUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchClassResult() {
        viewModelScope.launch {
            val classDetailDeferred = async { getClassDetailUseCase(classId) }
            val classBattleDeferred = async { getClassBattleUseCase(classId) }
            val classResult = getClassResultUseCase(classId).getOrElse { exception ->
                failClassResult(exception)
                return@launch
            }
            val tabContent = loadTabContent(classResult).getOrElse { exception ->
                failClassResult(exception)
                return@launch
            }
            val classDetail = classDetailDeferred.await().getOrNull()
            val classBattle = classBattleDeferred.await().getOrNull()
            if (classDetail == null || classBattle == null) {
                failClassResult(null)
                return@launch
            }

            val mutation = ClassResultMutation.ClassResultLoaded(
                className = classDetail.name,
                isInProgress = !classResult.closed,
                tag = classBattle.battle.categoryTags.firstOrNull()?.name,
                battleTitle = classBattle.battle.battleInfo.title,
                deadline = parseServerLocalDateTime(classResult.closeAt),
                summary = classResult.stats.toUiModel(),
                tabContent = tabContent
            )
            _uiState.update { reduce(it, mutation) }

            val isActivityLoadFailed =
                tabContent.hasReportTab && tabContent.receivedLikeCount == null
            if (isActivityLoadFailed) sendEvent(ClassResultUiEvent.ShowLoadFailedToast)
        }
    }

    private suspend fun loadTabContent(
        classResult: ClassResultBoard
    ): Result<ClassResultTabContentUiModel> = coroutineScope {
        val hasSummaryTab =
            ClassRole.from(classResult.myRole).isOwner && classResult.insightState != null
        val hasReportTab = classResult.myReportState != null
        val insightDeferred = async {
            if (hasSummaryTab) getClassResultInsightUseCase(classId) else Result.success(null)
        }
        val myReportDeferred = async {
            if (hasReportTab) getClassResultMyReportUseCase(classId) else Result.success(null)
        }
        val myActivityDeferred = async {
            if (hasReportTab) getClassResultMyActivityUseCase(classId) else Result.success(null)
        }
        val insight = insightDeferred.await().getOrElse { exception ->
            return@coroutineScope Result.failure(exception)
        }
        val myReport = myReportDeferred.await().getOrElse { exception ->
            return@coroutineScope Result.failure(exception)
        }
        val myActivity = myActivityDeferred.await().getOrNull()

        val tabContent = ClassResultTabContentUiModel(
            hasSummaryTab = hasSummaryTab,
            hasReportTab = hasReportTab,
            insight = insight?.toUiModel(),
            report = myReport?.toUiModel(),
            receivedLikeCount = myActivity?.receivedLikeCount
        )
        Result.success(tabContent)
    }

    private fun retryInsight(state: ClassResultUiState) {
        if (!state.isInsightRetryEnabled) return

        viewModelScope.launch {
            retryClassResultInsightUseCase(classId)
                .onSuccess { insight ->
                    val mutation = ClassResultMutation.InsightRetried(insight.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassResultMutation.RequestFailed) }
                    sendEvent(ClassResultUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun retryReport(state: ClassResultUiState) {
        if (!state.isReportRetryEnabled) return

        viewModelScope.launch {
            retryClassResultMyReportUseCase(classId)
                .onSuccess { report ->
                    val mutation = ClassResultMutation.ReportRetried(report.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassResultMutation.RequestFailed) }
                    sendEvent(ClassResultUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun failClassResult(exception: Throwable?) {
        _uiState.update { reduce(it, ClassResultMutation.ClassResultLoadFailed) }
        sendEvent(loadFailedEvent(exception))
    }

    private fun loadFailedEvent(exception: Throwable?): ClassResultUiEvent =
        when ((exception as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_409_RESULT_EXPIRED -> ClassResultUiEvent.ShowResultExpiredToast
            else -> ClassResultUiEvent.ShowLoadFailedToast
        }
}