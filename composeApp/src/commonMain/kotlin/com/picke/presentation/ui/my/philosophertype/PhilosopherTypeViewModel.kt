package com.picke.presentation.ui.my.philosophertype

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.mypage.usecase.GetPhilosopherTypeUseCase
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeMutation
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiAction
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiEvent
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiState
import com.picke.presentation.ui.my.philosophertype.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PhilosopherTypeViewModel(
    private val getPhilosopherTypeUseCase: GetPhilosopherTypeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhilosopherTypeUiState())
    val uiState: StateFlow<PhilosopherTypeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PhilosopherTypeUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PhilosopherTypeUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchPhilosopherType()
    }

    fun onAction(action: PhilosopherTypeUiAction) {
        when (action) {
            PhilosopherTypeUiAction.BackClick -> sendEvent(PhilosopherTypeUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: PhilosopherTypeUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchPhilosopherType() {
        viewModelScope.launch {
            getPhilosopherTypeUseCase()
                .onSuccess { philosopherType ->
                    val mutation =
                        PhilosopherTypeMutation.PhilosopherTypeLoaded(philosopherType?.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    val mutation = PhilosopherTypeMutation.PhilosopherTypeLoadFailed
                    _uiState.update { reduce(it, mutation) }
                    sendEvent(PhilosopherTypeUiEvent.ShowLoadFailedToast)
                }
        }
    }
}