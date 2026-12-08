package com.picke.presentation.ui.sharedphilosophertype

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.feature.share.usecase.GetSharedPhilosopherTypeUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.my.philosophertype.model.toUiModel
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeMutation
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeUiAction
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeUiEvent
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SharedPhilosopherTypeViewModel(
    savedStateHandle: SavedStateHandle,
    private val getSharedPhilosopherTypeUseCase: GetSharedPhilosopherTypeUseCase
) : ViewModel() {

    private val shareKey: String =
        savedStateHandle.toRoute<AppRoute.SharedPhilosopherType>().shareKey

    private val _uiState = MutableStateFlow(SharedPhilosopherTypeUiState())
    val uiState: StateFlow<SharedPhilosopherTypeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SharedPhilosopherTypeUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<SharedPhilosopherTypeUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchPhilosopherType()
    }

    fun onAction(action: SharedPhilosopherTypeUiAction) {
        when (action) {
            SharedPhilosopherTypeUiAction.BackClick -> sendEvent(SharedPhilosopherTypeUiEvent.NavigateBack)

            SharedPhilosopherTypeUiAction.MyPhilosopherTypeClick -> {
                sendEvent(SharedPhilosopherTypeUiEvent.NavigateToHome)
            }
        }
    }

    private fun sendEvent(event: SharedPhilosopherTypeUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchPhilosopherType() {
        viewModelScope.launch {
            getSharedPhilosopherTypeUseCase(shareKey)
                .onSuccess { philosopherType ->
                    val uiModel = philosopherType.toUiModel()
                    val mutation = SharedPhilosopherTypeMutation.PhilosopherTypeLoaded(uiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    val mutation = SharedPhilosopherTypeMutation.PhilosopherTypeLoadFailed
                    _uiState.update { reduce(it, mutation) }
                    sendEvent(SharedPhilosopherTypeUiEvent.ShowLoadFailedToast)
                }
        }
    }
}