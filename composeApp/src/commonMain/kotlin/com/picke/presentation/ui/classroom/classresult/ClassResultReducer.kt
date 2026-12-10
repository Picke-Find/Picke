package com.picke.presentation.ui.classroom.classresult

import com.picke.presentation.ui.classroom.classresult.model.ClassResultMutation
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiState

internal fun reduce(state: ClassResultUiState, mutation: ClassResultMutation): ClassResultUiState =
    when (mutation) {
        is ClassResultMutation.ClassResultLoaded -> state.copy(
            isLoading = false,
            className = mutation.className,
            isInProgress = mutation.isInProgress,
            tag = mutation.tag,
            battleTitle = mutation.battleTitle,
            deadline = mutation.deadline,
            hasSummaryTab = mutation.hasSummaryTab,
            summary = mutation.summary,
            insight = mutation.insight
        )

        ClassResultMutation.ClassResultLoadFailed -> state.copy(isLoading = false)
    }