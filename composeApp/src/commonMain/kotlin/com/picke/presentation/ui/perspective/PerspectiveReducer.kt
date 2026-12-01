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
    }

internal fun reduce(state: PerspectiveUiState, mutation: PerspectiveMutation): PerspectiveUiState =
    when (mutation) {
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
                battleTitle = mutation.battleTitle,
                opinionChanged = mutation.opinionChanged,
                voteOptions = mutation.voteOptions,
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
    }