package com.picke.presentation.ui.classroom.classcreate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.classroom.usecase.GetClassBattleRecommendationsUseCase
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateDialog
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMethod
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMutation
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateStep
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiAction
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiEvent
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiState
import com.picke.presentation.ui.classroom.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassCreateViewModel(
    private val getClassBattleRecommendationsUseCase: GetClassBattleRecommendationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassCreateUiState())
    val uiState: StateFlow<ClassCreateUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassCreateUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassCreateUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: ClassCreateUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassCreateUiState, action: ClassCreateUiAction) {
        when (action) {
            is ClassCreateUiAction.StateOnly -> Unit

            ClassCreateUiAction.BackClick -> navigateBack(state)

            ClassCreateUiAction.NextClick -> submitStep(state)

            is ClassCreateUiAction.BattlePreviewClick -> {
                sendEvent(ClassCreateUiEvent.NavigateToBattlePreview(action.battleId))
            }
        }
    }

    private fun sendEvent(event: ClassCreateUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun navigateBack(state: ClassCreateUiState) {
        if (state.previousStep != null) return

        sendEvent(ClassCreateUiEvent.NavigateBack)
    }

    private fun submitStep(state: ClassCreateUiState) {
        if (!state.isNextEnabled) return

        if (state.nextStep != ClassCreateStep.SELECTION) return

        when (state.method) {
            ClassCreateMethod.CONTENT -> fetchRecommendedBattles(state)
            ClassCreateMethod.AI_TOPIC -> suggestTopics()
        }
    }

    private fun fetchRecommendedBattles(state: ClassCreateUiState) {
        viewModelScope.launch {
            getClassBattleRecommendationsUseCase(
                difficulty = state.selectedLevel.apiValue,
                categories = state.selectedCategories.map { it.apiValue },
                keyword = state.topic.trim().ifBlank { null }
            ).onSuccess { recommendations ->
                val battles = recommendations.map { it.toUiModel() }
                _uiState.update { reduce(it, ClassCreateMutation.BattlesLoaded(battles)) }
            }.onFailure {
                val mutation =
                    ClassCreateMutation.RequestFailed(ClassCreateDialog.BATTLE_SEARCH_FAILED)
                _uiState.update { reduce(it, mutation) }
            }
        }
    }

    private fun suggestTopics() {
        // TODO: API 연동 - 커스텀 배틀 주제 초안 생성·추천
        _uiState.update { reduce(it, ClassCreateMutation.BattlesLoaded(emptyList())) }
    }
}