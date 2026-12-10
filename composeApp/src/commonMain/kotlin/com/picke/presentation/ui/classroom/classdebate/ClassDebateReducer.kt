package com.picke.presentation.ui.classroom.classdebate

import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateMutation
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateStatus
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiAction
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiState

internal fun reduce(state: ClassDebateUiState, action: ClassDebateUiAction): ClassDebateUiState =
    when (action) {
        is ClassDebateUiAction.SideEffectOnly -> state

        ClassDebateUiAction.RetryClick -> if (state.isRetryVisible) state.copy(isRequesting = true) else state

        is ClassDebateUiAction.SendClick -> {
            if (state.isReplySendable(action.content)) {
                state.copy(isRequesting = true, replyRejectionMessage = null)
            } else {
                state
            }
        }

        ClassDebateUiAction.FinalVoteConfirm,
        ClassDebateUiAction.FinalVoteDialogDismiss -> state.copy(isFinalVoteDialogVisible = false)
    }

internal fun reduce(state: ClassDebateUiState, mutation: ClassDebateMutation): ClassDebateUiState {
    val reduced = when (mutation) {
        ClassDebateMutation.RequestFailed -> state

        is ClassDebateMutation.DebateLoaded -> {
            state.copy(
                isLoading = false,
                battleTitle = mutation.battleTitle,
                debate = mutation.debate
            )
        }

        ClassDebateMutation.DebateLoadFailed -> state.copy(isLoading = false)

        is ClassDebateMutation.DebateRetried -> state.copy(debate = mutation.debate)

        is ClassDebateMutation.ReplySubmitted -> {
            state.copy(
                debate = mutation.debate,
                failedReply = null,
                isFinalVoteDialogVisible = mutation.debate.status == ClassDebateStatus.COMPLETED
            )
        }

        is ClassDebateMutation.ReplyFailed -> state.copy(failedReply = mutation.failedReply)

        is ClassDebateMutation.ReplyRejected -> {
            state.copy(failedReply = null, replyRejectionMessage = mutation.message)
        }
    }
    return if (mutation is ClassDebateMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}