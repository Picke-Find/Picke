package com.picke.presentation.ui.classroom.classmyopinion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import com.picke.domain.common.model.BattleTarget
import com.picke.domain.feature.classroom.usecase.GetClassMembersUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultMyActivityUseCase
import com.picke.domain.feature.perspective.usecase.GetMyPerspectivesUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyCommentUiModel
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyOpinionMutation
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyOpinionUiAction
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyOpinionUiEvent
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyOpinionUiState
import com.picke.presentation.ui.classroom.classmyopinion.model.toUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveStatus
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassMyOpinionViewModel(
    savedStateHandle: SavedStateHandle,
    private val getMyPerspectivesUseCase: GetMyPerspectivesUseCase,
    private val getClassMembersUseCase: GetClassMembersUseCase,
    private val getClassResultMyActivityUseCase: GetClassResultMyActivityUseCase
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassMyOpinion>().classId

    private val _uiState = MutableStateFlow(ClassMyOpinionUiState())
    val uiState: StateFlow<ClassMyOpinionUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassMyOpinionUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassMyOpinionUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists = CursorPagingCache(viewModelScope) { _: Unit, cursor, _ ->
        getClassResultMyActivityUseCase(classId, cursor)
            .map { myActivity -> myActivity.comments.toCursorPage { it.toUiModel() } }
    }

    val comments: Flow<PagingData<ClassMyCommentUiModel>> = pagingLists.get(Unit)

    init {
        fetchMyOpinion()
    }

    fun onAction(action: ClassMyOpinionUiAction) {
        when (action) {
            ClassMyOpinionUiAction.BackClick -> sendEvent(ClassMyOpinionUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: ClassMyOpinionUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchMyOpinion() {
        viewModelScope.launch {
            val perspectivesDeferred =
                async { getMyPerspectivesUseCase(BattleTarget.Class(classId)) }
            val membersDeferred = async { getClassMembersUseCase(classId) }
            val myPerspectives = perspectivesDeferred.await().getOrNull()
            val members = membersDeferred.await().getOrNull()

            if (myPerspectives == null || members == null) {
                _uiState.update { reduce(it, ClassMyOpinionMutation.MyOpinionLoadFailed) }
                sendEvent(ClassMyOpinionUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val perspectives = myPerspectives
                .filter { PerspectiveStatus.from(it.status) == PerspectiveStatus.PUBLISHED }
                .map { it.toUiModel() }
            val myDisplayName = members.firstOrNull { it.me }?.displayName ?: ""
            val mutation = ClassMyOpinionMutation.MyOpinionLoaded(perspectives, myDisplayName)
            _uiState.update { reduce(it, mutation) }
        }
    }
}