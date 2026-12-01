package com.picke.presentation.ui.perspective

import com.picke.presentation.ui.perspective.model.PerspectiveMutation
import com.picke.presentation.ui.perspective.model.PerspectiveUiAction
import com.picke.presentation.ui.perspective.model.PerspectiveUiState

internal fun reduce(state: PerspectiveUiState, action: PerspectiveUiAction): PerspectiveUiState =
    when (action) {
        is PerspectiveUiAction.SideEffectOnly -> state

        PerspectiveUiAction.Refresh -> if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state

        PerspectiveUiAction.ListEndReach -> if (state.isNextFetchEnabled) state.copy(isListLoading = true) else state
    }

internal fun reduce(state: PerspectiveUiState, mutation: PerspectiveMutation): PerspectiveUiState =
    when (mutation) {
        is PerspectiveMutation.PerspectivesLoaded -> {
            state.copy(
                isLoading = false,
                isRefreshing = false,
                battleTitle = mutation.battleTitle,
                opinionChanged = mutation.opinionChanged,
                voteOptions = mutation.voteOptions,
                myPerspective = mutation.myPerspective,
                perspectives = mutation.page.perspectives,
                nextCursor = mutation.page.nextCursor,
                hasNext = mutation.page.hasNext
            )
        }

        PerspectiveMutation.PerspectivesLoadFailed -> {
            state.copy(
                isLoading = false,
                isRefreshing = false
            )
        }

        is PerspectiveMutation.NextPerspectivesLoaded -> {
            val perspectives = state.perspectives + mutation.page.perspectives
            state.copy(
                isListLoading = false,
                perspectives = perspectives.distinctBy { it.perspectiveId },
                nextCursor = mutation.page.nextCursor,
                hasNext = mutation.page.hasNext
            )
        }

        PerspectiveMutation.NextPerspectivesLoadFailed -> state.copy(isListLoading = false)
    }