package com.picke.presentation.ui.perspective

import com.picke.presentation.ui.perspective.model.PerspectiveListUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveMutation
import com.picke.presentation.ui.perspective.model.PerspectiveUiAction
import com.picke.presentation.ui.perspective.model.PerspectiveUiState

internal fun reduce(state: PerspectiveUiState, action: PerspectiveUiAction): PerspectiveUiState =
    when (action) {
        is PerspectiveUiAction.SideEffectOnly -> state

        is PerspectiveUiAction.OptionTabSelect -> {
            val list = state.listOrSeed(action.optionId)
            state.copy(
                lists = state.lists + (action.optionId to list),
                selectedOptionId = action.optionId
            )
        }

        is PerspectiveUiAction.SortSelect -> {
            if (state.sort == action.sort) {
                state
            } else {
                val list = PerspectiveListUiModel(hasNext = true, isLoading = true)
                state.copy(
                    lists = mapOf(state.selectedOptionId to list),
                    sort = action.sort
                )
            }
        }

        PerspectiveUiAction.Refresh -> {
            if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state
        }

        PerspectiveUiAction.ListEndReach -> {
            val list = state.selectedList
            if (list.isNextFetchEnabled) {
                state.copy(lists = state.lists + (state.selectedOptionId to list.copy(isLoading = true)))
            } else {
                state
            }
        }

        is PerspectiveUiAction.EditClick -> state.copy(editingPerspectiveId = action.perspectiveId)

        is PerspectiveUiAction.DeleteClick -> state.copy(deletingPerspectiveId = action.perspectiveId)

        is PerspectiveUiAction.SubmitClick -> {
            if (state.isSubmitEnabled(action.content)) state.copy(isRequesting = true) else state
        }

        PerspectiveUiAction.DeleteConfirm -> {
            state.copy(
                isRequesting = state.isRequesting || state.isDeleteEnabled,
                deletingPerspectiveId = null
            )
        }

        PerspectiveUiAction.DeleteDismiss -> state.copy(deletingPerspectiveId = null)
    }

internal fun reduce(state: PerspectiveUiState, mutation: PerspectiveMutation): PerspectiveUiState {
    val reduced = when (mutation) {
        PerspectiveMutation.RequestFailed -> state

        is PerspectiveMutation.PerspectivesLoaded -> {
            val list = PerspectiveListUiModel(
                perspectives = mutation.page.perspectives,
                nextCursor = mutation.page.nextCursor,
                hasNext = mutation.page.hasNext
            )
            val selectedLists = state.lists.filterKeys { it == state.selectedOptionId }
            val lists = if (mutation.sort == state.sort) {
                selectedLists + (mutation.optionId to list)
            } else {
                state.lists
            }
            state.copy(
                isLoading = false,
                isRefreshing = false,
                battle = mutation.battle,
                myPerspective = mutation.myPerspective,
                lists = lists
            )
        }

        PerspectiveMutation.PerspectivesLoadFailed -> {
            state.copy(
                isLoading = false,
                isRefreshing = false
            )
        }

        is PerspectiveMutation.PerspectivePageLoaded -> {
            val list = state.lists[mutation.optionId]
            if (list == null || mutation.sort != state.sort) {
                state
            } else {
                val perspectives = list.perspectives + mutation.page.perspectives
                val loadedList = list.copy(
                    perspectives = perspectives.distinctBy { it.perspectiveId },
                    nextCursor = mutation.page.nextCursor,
                    hasNext = mutation.page.hasNext,
                    isLoading = false
                )
                state.copy(lists = state.lists + (mutation.optionId to loadedList))
            }
        }

        is PerspectiveMutation.PerspectivePageLoadFailed -> {
            val list = state.lists[mutation.optionId]
            if (list == null || mutation.sort != state.sort) {
                state
            } else {
                state.copy(lists = state.lists + (mutation.optionId to list.copy(isLoading = false)))
            }
        }

        PerspectiveMutation.PerspectiveSubmitted -> state.copy(editingPerspectiveId = null)

        is PerspectiveMutation.PerspectiveDeleted -> {
            val deletedId = mutation.perspectiveId
            val lists = state.lists.mapValues { (_, list) ->
                list.copy(perspectives = list.perspectives.filter { it.perspectiveId != deletedId })
            }
            state.copy(
                myPerspective = state.myPerspective?.takeIf { it.perspectiveId != deletedId },
                lists = lists,
                editingPerspectiveId = state.editingPerspectiveId?.takeIf { it != deletedId }
            )
        }
    }
    return if (mutation is PerspectiveMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}

internal fun PerspectiveUiState.listOrSeed(optionId: Long?): PerspectiveListUiModel {
    val list = lists[optionId]
    if (list != null) return list

    val allList = lists[null]
    val seed = PerspectiveListUiModel(
        perspectives = allList?.perspectives?.filter { it.optionId == optionId } ?: emptyList(),
        hasNext = allList?.hasNext ?: true
    )
    return seed.copy(isLoading = seed.isFirstFetchNeeded)
}